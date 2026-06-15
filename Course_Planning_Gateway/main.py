from __future__ import annotations

import asyncio
import time
import uuid
from contextlib import asynccontextmanager
from typing import Any

import httpx
from fastapi import FastAPI, HTTPException, Query, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    core_service_url: str = Field("http://localhost:8080", alias="SPRING_API_URL")
    discovery_service_url: str = Field("http://localhost:8002", alias="DISCOVERY_API_URL")
    frontend_url: str = "http://localhost:5173"
    request_timeout_seconds: float = 12.0
    model_config = SettingsConfigDict(env_file=".env", extra="ignore", populate_by_name=True)


settings = Settings()


@asynccontextmanager
async def lifespan(app: FastAPI):
    app.state.client = httpx.AsyncClient(timeout=settings.request_timeout_seconds)
    yield
    await app.state.client.aclose()


app = FastAPI(
    title="Academic Course Planner API Gateway",
    version="1.0.0",
    description="Single entry point for Spring Boot/PostgreSQL and Node.js/MongoDB services.",
    lifespan=lifespan,
)
app.add_middleware(
    CORSMiddleware,
    allow_origins=[settings.frontend_url],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
    expose_headers=["X-Trace-Id", "X-Response-Time-Ms"],
)


@app.middleware("http")
async def trace_requests(request: Request, call_next):
    started = time.perf_counter()
    request.state.trace_id = request.headers.get("X-Trace-Id", str(uuid.uuid4()))
    response = await call_next(request)
    response.headers["X-Trace-Id"] = request.state.trace_id
    response.headers["X-Response-Time-Ms"] = str(round((time.perf_counter() - started) * 1000, 2))
    return response


def forwarded_headers(request: Request) -> dict[str, str]:
    headers = {"Accept": "application/json", "X-Trace-Id": request.state.trace_id}
    if request.headers.get("authorization"):
        headers["Authorization"] = request.headers["authorization"]
    if request.headers.get("content-type"):
        headers["Content-Type"] = request.headers["content-type"]
    return headers


async def proxy(request: Request, base_url: str, path: str) -> JSONResponse:
    client: httpx.AsyncClient = request.app.state.client
    try:
        response = await client.request(
            method=request.method,
            url=f"{base_url.rstrip('/')}/{path.lstrip('/')}",
            params=request.query_params,
            content=(await request.body()) or None,
            headers=forwarded_headers(request),
        )
    except httpx.TimeoutException as exc:
        target_url = f"{base_url.rstrip('/')}/{path.lstrip('/')}"
        raise HTTPException(status_code=504, detail=f"Downstream service timed out: {target_url}") from exc
    except httpx.RequestError as exc:
        target_url = f"{base_url.rstrip('/')}/{path.lstrip('/')}"
        raise HTTPException(status_code=503, detail=f"Downstream service is unavailable: {target_url}") from exc
    try:
        payload: Any = response.json()
    except ValueError:
        payload = {"code": response.status_code, "message": response.text}
    return JSONResponse(status_code=response.status_code, content=payload)


@app.get("/")
async def root():
    return {
        "name": "Academic Course Planner API Gateway",
        "status": "UP",
        "docs": "/docs",
        "services": ["Spring Boot planning core", "Node.js semantic course discovery"],
    }


@app.get("/api/health")
async def health(request: Request):
    client: httpx.AsyncClient = request.app.state.client

    async def check(name: str, url: str):
        try:
            response = await client.get(url, timeout=3.0)
            return {"service": name, "status": "UP" if response.is_success else "DEGRADED", "httpStatus": response.status_code}
        except httpx.RequestError:
            return {"service": name, "status": "DOWN"}

    core, discovery = await asyncio.gather(
        check("spring-planning-core", f"{settings.core_service_url}/api/health"),
        check("node-course-discovery", f"{settings.discovery_service_url}/api/health"),
    )
    spring_status = "UP" if core["status"] == "UP" else "DOWN"
    discovery_status = "UP" if discovery["status"] == "UP" else "DOWN"
    overall = "UP" if spring_status == "UP" and discovery_status == "UP" else "DEGRADED"
    return {
        "status": overall,
        "gateway": "UP",
        "spring": spring_status,
        "discovery": discovery_status,
        "dependencies": [core, discovery]
    }


@app.api_route("/api/auth/{action}", methods=["GET", "POST"])
async def auth(action: str, request: Request):
    if action not in {"signup", "signin", "me", "login", "register"}:
        raise HTTPException(status_code=404, detail="Authentication route not found")
    return await proxy(request, settings.core_service_url, f"api/auth/{action}")


@app.get("/api/course-discovery")
async def course_discovery(request: Request, q: str = Query(min_length=2, max_length=250), limit: int = Query(8, ge=1, le=20)):
    client: httpx.AsyncClient = request.app.state.client
    headers = forwarded_headers(request)

    async def relational_search():
        try:
            response = await client.get(
                f"{settings.core_service_url}/api/courses/search",
                params={"q": q},
                headers=headers,
            )
            return {"available": response.is_success, "payload": response.json()}
        except (httpx.RequestError, ValueError):
            return {"available": False, "payload": {"data": []}}

    async def semantic_search():
        try:
            response = await client.post(
                f"{settings.discovery_service_url}/api/knowledge/search",
                json={"query": q, "limit": limit},
                headers=headers,
            )
            return {"available": response.is_success, "payload": response.json()}
        except (httpx.RequestError, ValueError):
            return {"available": False, "payload": {"data": []}}

    relational, semantic = await asyncio.gather(relational_search(), semantic_search())
    if not relational["available"] and not semantic["available"]:
        raise HTTPException(status_code=503, detail="Course discovery services are unavailable")
    relational_data = relational["payload"].get("data", []) if isinstance(relational["payload"], dict) else []
    semantic_data = semantic["payload"].get("data", []) if isinstance(semantic["payload"], dict) else []
    return {
        "code": 200,
        "query": q,
        "data": {
            "semanticResults": semantic_data,
            "keywordMatches": relational_data,
            "mode": semantic["payload"].get("mode", "RELATIONAL_ONLY") if isinstance(semantic["payload"], dict) else "RELATIONAL_ONLY",
            "guidance": "Semantic results rank courses by meaning and context; keyword matches come from PostgreSQL.",
        },
        "serviceStatus": {"core": relational["available"], "discovery": semantic["available"]},
    }


@app.api_route("/api/knowledge", methods=["GET", "POST"])
@app.api_route("/api/knowledge/{path:path}", methods=["GET", "POST", "PUT", "PATCH", "DELETE"])
async def discovery_proxy(request: Request, path: str = ""):
    suffix = f"api/knowledge/{path}" if path else "api/knowledge"
    return await proxy(request, settings.discovery_service_url, suffix)


@app.api_route("/api/{path:path}", methods=["GET", "POST", "PUT", "PATCH", "DELETE"])
async def core_proxy(path: str, request: Request):
    if path.startswith(("auth/", "knowledge", "course-discovery", "health")):
        raise HTTPException(status_code=404, detail="Route not found")
    return await proxy(request, settings.core_service_url, f"api/{path}")

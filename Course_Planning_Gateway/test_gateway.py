import pytest
from fastapi.testclient import TestClient
from main import app

def test_gateway_root():
    with TestClient(app) as client:
        response = client.get("/")
        assert response.status_code == 200
        json_data = response.json()
        assert "Academic Course Planner API Gateway" in json_data["name"]
        assert json_data["status"] == "UP"

def test_gateway_health():
    with TestClient(app) as client:
        response = client.get("/api/health")
        assert response.status_code == 200
        json_data = response.json()
        assert "gateway" in json_data
        assert json_data["gateway"] == "UP"
        assert "dependencies" in json_data

def test_gateway_invalid_auth_action():
    with TestClient(app) as client:
        response = client.post("/api/auth/invalid-action")
        assert response.status_code == 404
        assert response.json()["detail"] == "Route not found" or response.json()["detail"] == "Authentication route not found"

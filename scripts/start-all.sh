#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
trap 'kill 0' EXIT
(cd "$ROOT/Course_Planning_Core" && ./mvnw spring-boot:run) &
(cd "$ROOT/Course_Discovery_Service" && npm install && npm run dev) &
(cd "$ROOT/Course_Planning_Gateway" && python -m venv venv && source venv/bin/activate && pip install -r requirements.txt && uvicorn main:app --reload --port 8000) &
(cd "$ROOT/Course_Planning_Frontend" && npm install && npm run dev) &
wait

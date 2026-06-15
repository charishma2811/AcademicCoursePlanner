$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$Root\Course_Planning_Core'; .\mvnw.cmd spring-boot:run"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$Root\Course_Discovery_Service'; npm install; npm run dev"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$Root\Course_Planning_Gateway'; python -m venv venv; .\venv\Scripts\Activate.ps1; pip install -r requirements.txt; uvicorn main:app --reload --port 8000"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$Root\Course_Planning_Frontend'; npm install; npm run dev"
Write-Host "Services launched. PostgreSQL and MongoDB must already be running." -ForegroundColor Green

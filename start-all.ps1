# Starts Kafka, Keycloak and every service, in the right order.
# Usage: powershell -ExecutionPolicy Bypass -File .\start-all.ps1
$root = $PSScriptRoot

function Wait-Port($port, $name) {
    Write-Host "Waiting for $name (port $port)..."
    while (-not (Test-NetConnection -ComputerName localhost -Port $port -InformationLevel Quiet -WarningAction SilentlyContinue)) {
        Start-Sleep -Seconds 3
    }
    Write-Host "$name is up." -ForegroundColor Green
}

function Start-Module($name, $port) {
    Start-Process powershell -WorkingDirectory $root -ArgumentList "-NoExit", "-Command", ".\mvnw.cmd -pl $name spring-boot:run"
    Wait-Port $port $name
}

docker compose -f "$root\docker-compose.yml" up -d
Wait-Port 9092 "kafka"
Wait-Port 8180 "keycloak"

Start-Module "config-service" 8888
Start-Module "discovery-service" 8761
Start-Module "customer-service" 8056
Start-Module "ebank-service" 8057
Start-Module "credit-service" 8068
Start-Module "notification-service" 8071
Start-Module "gateway-service" 9999

# The assistant is optional: it needs an OpenAI key
if ($env:OPENAI_API_KEY) { Start-Module "telegram-bot-service" 8070 }

Write-Host "Ready. Now start the front end: cd angular-front; npm install; npm start" -ForegroundColor Green

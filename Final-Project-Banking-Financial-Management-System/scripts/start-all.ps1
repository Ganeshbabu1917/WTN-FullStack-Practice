$ErrorActionPreference = "Stop"

$root = Split-Path $PSScriptRoot -Parent
$vault = Join-Path $env:LOCALAPPDATA "BankingSystem"
$kafka = "C:\WIPROPHASE2\kafka_2.13-4.4.0"

function Load-Secret {
    param($name)

    $file = Join-Path $vault ($name + ".txt")

    $secure = Get-Content $file -ErrorAction Stop |
        ConvertTo-SecureString

    return [System.Net.NetworkCredential]::new("", $secure).Password
}

function Test-Port {
    param($port)

    return [bool](Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
}

function Wait-Port {
    param($port, $name)

    for ($i = 0; $i -lt 120; $i++) {

        if (Test-Port $port) {
            Write-Host "RUNNING: $name on $port" -ForegroundColor Green
            return
        }

        Start-Sleep -Seconds 2
    }

    throw "Startup timeout: $name on port $port"
}

$env:BANKING_JWT_SECRET = Load-Secret "jwt-secret"
$env:BANKING_INTERNAL_SECRET = Load-Secret "internal-secret"
$env:BANKING_AUTH_DB_PASSWORD = Load-Secret "auth-db-password"
$env:BANKING_CUSTOMER_DB_PASSWORD = Load-Secret "customer-db-password"
$env:BANKING_ACCOUNT_DB_PASSWORD = Load-Secret "account-db-password"
$env:BANKING_TRANSACTION_DB_PASSWORD = Load-Secret "transaction-db-password"
$env:BANKING_TRANSFER_DB_PASSWORD = Load-Secret "transfer-db-password"
$env:BANKING_NOTIFICATION_DB_PASSWORD = Load-Secret "notification-db-password"

if (-not (Test-Port 3306)) {
    Start-Service MySQL80
    Wait-Port 3306 "MySQL"
}

Write-Host "RUNNING: MySQL" -ForegroundColor Green

if (-not (Test-Port 9092)) {

    $env:KAFKA_HEAP_OPTS = "-Xms512M -Xmx1G"

    Start-Process powershell.exe -WorkingDirectory $kafka -ArgumentList @(
        "-NoExit",
        "-Command",
        '$Host.UI.RawUI.WindowTitle="Banking - Kafka"; .\bin\windows\kafka-server-start.bat .\config\server.properties'
    )

    Wait-Port 9092 "Kafka"
}

$services = [ordered]@{
    "discovery-server"      = 8761
    "auth-service"          = 8081
    "customer-service"      = 8082
    "account-service"       = 8083
    "transaction-service"   = 8084
    "fund-transfer-service" = 8085
    "notification-service"  = 8086
    "api-gateway"           = 8080
}

foreach ($name in $services.Keys) {

    $port = $services[$name]

    if (Test-Port $port) {
        Write-Host "ALREADY RUNNING: $name" -ForegroundColor Yellow
        continue
    }

    $dir = Join-Path "$root\backend" $name

    $command = '$Host.UI.RawUI.WindowTitle="Banking - ' + $name + '"; mvn spring-boot:run'

    Start-Process powershell.exe -WorkingDirectory $dir -ArgumentList @(
        "-NoExit",
        "-Command",
        $command
    )

    Wait-Port $port $name
}

if (-not (Test-Port 5173)) {

    Start-Process powershell.exe -WorkingDirectory "$root\frontend" -ArgumentList @(
        "-NoExit",
        "-Command",
        '$Host.UI.RawUI.WindowTitle="Banking - Frontend"; npm.cmd run dev'
    )

    Wait-Port 5173 "React Frontend"
}

Write-Host "Waiting for Eureka registration..." -ForegroundColor Cyan

Start-Sleep -Seconds 30

Write-Host ""
Write-Host "===== BANKING SYSTEM STARTED =====" -ForegroundColor Green
Write-Host "Frontend : http://localhost:5173"
Write-Host "Gateway  : http://localhost:8080"
Write-Host "Eureka   : http://localhost:8761"

Start-Process "http://localhost:5173"

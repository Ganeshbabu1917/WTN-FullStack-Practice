$ErrorActionPreference = "Continue"

$ports = @(5173,8080,8086,8085,8084,8083,8082,8081,8761)

foreach ($port in $ports) {

    $connections = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue

    foreach ($connection in $connections) {

        $process = Get-CimInstance Win32_Process -Filter ("ProcessId=" + $connection.OwningProcess)

        if ($process.CommandLine -match "com\.banking\.|Banking-Financial-Management-System") {

            Stop-Process -Id $connection.OwningProcess -Force -ErrorAction SilentlyContinue

            Write-Host "STOPPED: Banking port $port" -ForegroundColor Yellow
        }
        else {
            Write-Host "SKIPPED: Unverified process on port $port" -ForegroundColor Cyan
        }
    }
}

Write-Host "Banking application shutdown completed."
Write-Host "MySQL and Kafka were preserved."

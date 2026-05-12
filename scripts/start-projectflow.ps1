param(
    [string]$JavaHome = "C:\Program Files\Java\jdk-21.0.10"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $JavaHome)) {
    throw "JDK path not found: $JavaHome"
}

$env:JAVA_HOME = $JavaHome
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path

Write-Host "JAVA_HOME=$env:JAVA_HOME"
java -version
mvn -version

Write-Host "Starting MySQL with Docker Compose..."
docker compose up -d

Write-Host "Waiting for MySQL to become healthy..."
$maxAttempts = 60
for ($i = 1; $i -le $maxAttempts; $i++) {
    $status = docker inspect --format='{{json .State.Health.Status}}' projectflow-mysql 2>$null
    if ($status -eq '"healthy"') {
        Write-Host "MySQL is healthy."
        break
    }

    if ($i -eq $maxAttempts) {
        throw "MySQL container did not become healthy in time."
    }

    Start-Sleep -Seconds 2
}

Write-Host "Starting Spring Boot application..."
mvn clean spring-boot:run

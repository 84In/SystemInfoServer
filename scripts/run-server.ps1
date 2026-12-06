$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

if (-not (Test-Path "target/SystemInfoServer.jar")) {
    mvn -B clean package
}

if (-not (Test-Path "config/server.properties") -and (Test-Path "config/server.properties.example")) {
    Copy-Item "config/server.properties.example" "config/server.properties" -Force
}

java -jar "target/SystemInfoServer.jar"
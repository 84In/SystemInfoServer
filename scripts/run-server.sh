#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ ! -f "target/SystemInfoServer.jar" ]]; then
  mvn -B clean package
fi

if [[ ! -f "config/server.properties" && -f "config/server.properties.example" ]]; then
  cp "config/server.properties.example" "config/server.properties"
fi

java -jar "target/SystemInfoServer.jar"
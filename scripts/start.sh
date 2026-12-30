#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/prepare-nacos-env.sh
if [[ -x /usr/libexec/java_home ]] && /usr/libexec/java_home -F -v 21 >/dev/null 2>&1; then
    export JAVA_HOME="$(/usr/libexec/java_home -F -v 21)"
fi
mvn -B -ntp clean package
docker compose build
docker compose up -d user-service vehicle-service-1 gateway-service
bash scripts/smoke-test.sh gateway
docker compose up -d vehicle-service-2 alert-service mysql-driving mysql-carbon
bash scripts/smoke-test.sh alerts
docker compose up -d
bash scripts/smoke-test.sh

#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
base="${GATEWAY_URL:-http://127.0.0.1:8080}"
ready() {
    local service="$1" port="$2"
    docker compose exec -T "$service" bash -ec \
        'exec 3<>/dev/tcp/127.0.0.1/"$1"; printf "GET /actuator/health HTTP/1.0\r\nHost: localhost\r\n\r\n" >&3; grep -q "200" <&3' _ "$port" 2>/dev/null
}
for attempt in {1..120}; do
    if curl -fsS --max-time 3 "$base/actuator/health" 2>/dev/null | grep -q '"UP"' &&
       [[ "$(curl -s --max-time 3 -o /dev/null -w '%{http_code}' -H 'Content-Type: application/json' -d '{}' "$base/api/users/login")" == 401 ]]; then
        if [[ "${1:-}" == gateway ]]; then
            echo '[PASS] 网关及登录服务就绪'
            exit 0
        fi
        if [[ "${1:-}" == alerts ]] && ready vehicle-service-2 8082 && ready alert-service 8083; then
            echo '[PASS] 车辆第二实例和告警服务就绪'
            exit 0
        fi
        if [[ "${1:-}" != alerts ]] && ready vehicle-service-1 8082 && ready vehicle-service-2 8082 &&
           ready alert-service 8083 && ready driving-behavior-service 8084 &&
           ready carbon-service 8085 && ready user-service 8081; then
            echo '[PASS] 网关、五个业务服务及车辆双实例健康检查'
            exit 0
        fi
    fi
    sleep 2
done
docker compose ps
exit 1

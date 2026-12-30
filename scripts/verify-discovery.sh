#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/scaling-test.sh
if [[ "${1:-}" == "--failover" ]]; then
    trap 'docker compose start vehicle-service-2' EXIT
    docker compose stop vehicle-service-2
    for attempt in {1..12}; do
        if bash scripts/authorization-test.sh; then
            echo '[PASS] 单实例继续服务'
            docker compose start vehicle-service-2
            trap - EXIT
            for restart in {1..20}; do
                sleep 5
                if bash scripts/scaling-test.sh; then exit 0; fi
            done
            exit 1
        fi
        sleep 5
    done
    exit 1
fi

#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENV_FILE="${ROOT_DIR}/.env"

if [[ ! -f "${ENV_FILE}" ]]; then
    echo "缺少 ${ENV_FILE}，请先执行 bash scripts/prepare-nacos-env.sh"
    exit 1
fi

set -a
# shellcheck disable=SC1090
source "${ENV_FILE}"
set +a

CONSOLE_URL="${NACOS_CONSOLE_URL:-http://localhost:18080}"
USERNAME="${NACOS_USERNAME:-nacos}"
PASSWORD="${NACOS_PASSWORD:-}"

wait_for_console() {
    for _ in $(seq 1 60); do
        if curl -fsS "${CONSOLE_URL}/next/" >/dev/null 2>&1; then
            return 0
        fi
        sleep 2
    done
    echo "Nacos 控制台在 120 秒内未就绪：${CONSOLE_URL}"
    return 1
}

login() {
    if [[ -z "${PASSWORD}" ]]; then
        return 1
    fi
    local response
    response="$(curl -fsS -X POST "${CONSOLE_URL}/v3/auth/user/login" \
        -H "Content-Type: application/x-www-form-urlencoded" \
        --data-urlencode "username=${USERNAME}" \
        --data-urlencode "password=${PASSWORD}")" || return 1
    jq -e '.accessToken | strings | length>0' <<<"$response" >/dev/null
}

update_env_credentials() {
    local tmp
    tmp=$(mktemp "$ENV_FILE.tmp.XXXXXXXX")
    awk '!/^NACOS_(USERNAME|PASSWORD)=/' "$ENV_FILE" > "$tmp"
    printf "NACOS_USERNAME='%s'\nNACOS_PASSWORD='%s'\n" \
        "$USERNAME" "$PASSWORD" >> "$tmp"
    mv "$tmp" "$ENV_FILE"
}

wait_for_console

if login; then
    echo "Nacos 管理员已初始化，当前 .env 凭据登录成功。"
    exit 0
fi

RESPONSE="$(curl -sS -X POST "${CONSOLE_URL}/v3/auth/user/admin" \
    -H "Content-Type: application/json" \
    -d '{}')"

USERNAME=$(jq -er 'select(.code==0) | .data.username | strings | select(length>0)' <<<"$RESPONSE")
PASSWORD=$(jq -er 'select(.code==0) | .data.password | strings | select(length>0)' <<<"$RESPONSE")
[[ "$USERNAME$PASSWORD" != *"'"* && "$USERNAME$PASSWORD" != *$'\n'* ]] || exit 1
update_env_credentials

if ! login; then
    echo "管理员密码已写入 .env，但登录验证失败。"
    exit 1
fi

echo "Nacos 管理员 ${USERNAME} 初始化成功，密码已写入本地 .env。"

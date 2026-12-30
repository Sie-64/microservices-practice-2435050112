#!/bin/bash

set -euo pipefail

GATEWAY_URL_OVERRIDE="${GATEWAY_URL:-}"
NACOS_URL="${NACOS_URL:-http://127.0.0.1:8848}"
NACOS_CONFIG_API="${NACOS_CONFIG_API:-${NACOS_URL}/nacos/v3/admin/cs/config}"
NACOS_GROUP="${NACOS_GROUP:-COURSE_GROUP}"
DATA_ID="${DATA_ID:-user-service-dev.yaml}"
INITIAL_VALUE="${INITIAL_VALUE:-86400000}"
UPDATED_VALUE="${UPDATED_VALUE:-999999}"

section() {
    echo "========================================"
    echo "$1"
    echo "========================================"
}

read_config() {
    curl -fsS -H "Authorization: Bearer ${TOKEN}" "${CONFIG_URL}"
}

select_gateway() {
    local candidates=(
        "${GATEWAY_URL_OVERRIDE}"
        "http://127.0.0.1:8080"
        "http://[::1]:8080"
    )

    for candidate in "${candidates[@]}"; do
        if [[ -z "${candidate}" ]]; then
            continue
        fi
        if curl -g -fsS --max-time 2 "${candidate}/actuator/health" 2>/dev/null \
            | grep -q '"status":"UP"'; then
            GATEWAY_URL="${candidate}"
            return 0
        fi
    done

    echo "无法连接到网关，请确认 gateway-service 已启动并监听 8080 端口。" >&2
    return 1
}

publish_config() {
    local value="$1"
    local content="app:
  jwt:
    expire-time: ${value}"

    curl -fsS -X POST "${NACOS_CONFIG_API}" \
        --data-urlencode "dataId=${DATA_ID}" \
        --data-urlencode "groupName=${NACOS_GROUP}" \
        --data-urlencode "namespaceId=" \
        --data-urlencode "content=${content}" \
        --data-urlencode "type=yaml" >/dev/null
}

wait_for_value() {
    local expected="$1"
    local response=""

    for _ in $(seq 1 20); do
        response="$(read_config 2>/dev/null)" || {
            sleep 1
            continue
        }
        if [[ "${response}" == *"${expected}"* ]]; then
            echo "${response}"
            return 0
        fi
        sleep 1
    done

    echo "等待配置刷新超时，最后一次响应：${response}" >&2
    return 1
}

section "🚀 开始测试 Nacos 动态配置读取"

select_gateway
CONFIG_URL="${GATEWAY_URL}/api/users/config"
echo "网关地址：${GATEWAY_URL}"

CREDENTIALS=$(python3 -c 'import json,secrets; print(json.dumps(dict(username="config_"+secrets.token_hex(6),password=secrets.token_hex(12))))')
curl -fsS -H 'Content-Type: application/json' -d "$CREDENTIALS" "$GATEWAY_URL/api/users/register" >/dev/null
LOGIN_RESPONSE="$(
    curl -fsS -X POST "${GATEWAY_URL}/api/users/login" \
        -H "Content-Type: application/json" \
        -d "$CREDENTIALS"
)"
TOKEN="$(
    python3 -c 'import json, sys; print(json.load(sys.stdin)["data"]["token"])' \
        <<<"${LOGIN_RESPONSE}"
)"

echo "准备初始配置：${INITIAL_VALUE}"
publish_config "${INITIAL_VALUE}"

echo
echo "👉 第一次读取（初始配置为 ${INITIAL_VALUE}）："
FIRST_RESPONSE="$(wait_for_value "${INITIAL_VALUE}")"
echo "${FIRST_RESPONSE}"

echo
echo "发布新配置：${UPDATED_VALUE}"
publish_config "${UPDATED_VALUE}"

echo
echo "👉 第二次读取（动态刷新后，期望看到 ${UPDATED_VALUE}）："
SECOND_RESPONSE="$(wait_for_value "${UPDATED_VALUE}")"
echo "${SECOND_RESPONSE}"

if [[ "${SECOND_RESPONSE}" == *"${UPDATED_VALUE}"* ]]; then
    echo
    echo "✅ 验证通过：动态配置刷新生效！"
else
    echo
    echo "❌ 验证失败：配置未刷新。"
    exit 1
fi

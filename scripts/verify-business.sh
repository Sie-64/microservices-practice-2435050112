#!/usr/bin/env bash
set -euo pipefail
base="${GATEWAY_URL:-http://127.0.0.1:8080}/api"
work=$(mktemp -d)
trap 'rm -f "$work/body" "$work/headers"; rmdir "$work"' EXIT

# METHOD path expected-status [token] [JSON]
call() {
    local status
    local args=(-H 'Content-Type: application/json' -H 'X-User-Id: 999999' -H 'X-User-Role: ROLE_ADMIN')
    if [[ -n "${4:-}" ]]; then args+=(-H "Authorization: Bearer $4"); fi
    if [[ -n "${5:-}" ]]; then args+=(-d "$5"); fi
    status=$(curl -sS --max-time 30 -X "$1" "${args[@]}" -D "$work/headers" \
        -o "$work/body" -w '%{http_code}' "$base$2")
    if [[ "$status" != "$3" ]]; then
        echo "$1 $2 预期 $3，实际 $status" >&2
        exit 1
    fi
    if [[ "$status" == 2* ]]; then
        jq -e '.code=="SUCCESS"' "$work/body" >/dev/null
        data=$(jq -c '.data' "$work/body")
    fi
}
check() {
    jq -e "$@" <<<"$data" >/dev/null || { echo "断言失败 $*" >&2; exit 1; }
}
register() {
    name=test_$(openssl rand -hex 6)
    password=$(openssl rand -hex 12)
    user=$(jq -nc --arg username "$name" --arg password "$password" '{$username,$password,role:"ROLE_ADMIN"}')
    call POST /users/register 201 "" "$user"
    check '.role=="ROLE_USER" and (has("passwordHash")|not)'
    profile=$data
    call POST /users/register 409 "" "$user"
    call POST /users/login 401 "" "$(jq '.password="incorrect"' <<<"$user")"
    call POST /users/login 200 "" "$user"
    token=$(jq -er '.token' <<<"$data")
    call GET /users/me 200 "$token"
    check --argjson profile "$profile" '.==$profile'
}
call GET /vehicles 401
call GET /vehicles 401 invalid
call POST /users/register 400 "" '{"username":"x","password":"1"}'
register
b=$token
other=$(jq -er '.id' <<<"$profile")
register
a=$token
owner=$(jq -er '.id' <<<"$profile")
call GET /admin/settings 403 "$a"
call PUT /users/me 200 "$a" '{"nickname":"验收用户"}'
call GET /users/me 200 "$a"
check '.nickname=="验收用户"'
new=$(openssl rand -hex 12)
call PUT /users/password 200 "$a" "$(jq -nc --arg oldPassword "$password" --arg newPassword "$new" '{$oldPassword,$newPassword}')"
call POST /users/login 401 "" "$user"
call POST /users/login 200 "" "$(jq --arg new "$new" '.password=$new' <<<"$user")"
a=$(jq -er '.token' <<<"$data")
echo '[PASS] 注册、重复冲突、改密、JWT、伪造身份拦截'
if [[ "${1:-}" == auth ]]; then exit 0; fi

car=$(jq -nc --arg plateNumber "浙A$(openssl rand -hex 3)" --argjson ownerId "$other" '{$plateNumber,$ownerId,brand:"Demo"}')
call POST /vehicles 201 "$a" "$car"
check --argjson owner "$owner" '.ownerId==$owner'
id=$(jq -er '.id' <<<"$data")
detail=/vehicles/$id
call PUT "$detail" 200 "$a" "$car"
if [[ "${1:-}" == scaling ]]; then
    nodes=""
    for i in {1..12}; do
        call GET "$detail" 200 "$a"
        check --argjson id "$id" '.id==$id'
        nodes+=" $(awk 'tolower($1)=="x-vehicle-instance:" {print $2}' "$work/headers")"
    done
    [[ "$nodes" == *vehicle-1* && "$nodes" == *vehicle-2* ]]
    echo '[PASS] 双实例共享车辆数据'
    exit 0
fi
call GET /vehicles 200 "$b"
check '.==[]'
events=/driving-events/vehicle/$id
alerts=/alerts/vehicle/$id
report=/driving-reports/vehicle/$id/monthly?month=2026-11
carbon=/carbon/reports/vehicle/$id
monthly=$carbon/monthly?month=2026-11
month=$(jq -nc --argjson vehicleId "$id" '{$vehicleId,month:"2026-11"}')
event=$(jq -nc --argjson vehicleId "$id" '{$vehicleId,occurredAt:"2026-11-15T12:00:00",distanceKm:100,fuelLiters:10,energyKwh:20,maxSpeedKph:130}')
for path in "$detail" "$events" "$alerts" "$report" "$carbon" "$monthly"; do
    call GET "$path" 403 "$b"
done
call POST /driving-events 403 "$b" "$event"
call POST /carbon/reports 403 "$b" "$month"
call PUT "$detail" 403 "$b" "$car"
call DELETE "$detail" 403 "$b"
echo '[PASS] 车辆归属及五类资源跨用户访问拦截'
if [[ "${1:-}" == authorization ]]; then exit 0; fi

call POST /driving-events 201 "$a" "$event"
call POST /driving-events 201 "$a" "$(jq '.occurredAt="2026-12-01T00:00:00"|.maxSpeedKph=80' <<<"$event")"
call GET "$events" 200 "$a"
check 'length==2'
wait_one() {
    for i in {1..30}; do
        call GET "$1" 200 "$a"
        if [[ "$data" != "[]" ]]; then check 'length==1'; return; fi
        sleep 1
    done
    echo "等待超时 $1" >&2
    exit 1
}
wait_one "$alerts"
check '.[0].alertType=="HIGH_SPEED" and .[0].status=="PENDING"'
alert=$(jq -er '.[0].id' <<<"$data")
wait_one /users/notifications
check --argjson alert "$alert" '.[0].alertId==$alert'
call GET /users/notifications 200 "$b"
check '.==[]'
call PATCH "/alerts/$alert" 403 "$b" '{"status":"ACKNOWLEDGED"}'
call PATCH "/alerts/$alert" 409 "$a" '{"status":"RESOLVED"}'
for state in ACKNOWLEDGED RESOLVED; do
    call PATCH "/alerts/$alert" 200 "$a" "$(jq -nc --arg status "$state" '{$status}')"
    check --arg state "$state" '.status==$state'
done
echo '[PASS] 异常驾驶、异步告警、站内通知、状态流转'
call GET "$report" 200 "$a"
check '.tripCount==1 and .score==98'
for i in 1 2; do
    call POST /carbon/reports 201 "$a" "$month"
    check '.co2Kg==34.72'
    result=$data
done
call GET "$carbon" 200 "$a"
check 'length==1'
call GET "$monthly" 200 "$a"
check --argjson result "$result" '.==$result'
echo '[PASS] 月界过滤、驾驶评分 98、碳排 34.720 kg、重复生成仅一条'
call DELETE "$detail" 200 "$a"
call GET "$detail" 404 "$a"
echo '[PASS] 车辆归档'

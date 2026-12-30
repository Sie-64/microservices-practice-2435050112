"""Exercise the public gateway only. Every invocation uses two new accounts."""
import json
import os
import secrets
import sys
import time
import urllib.error
import urllib.request

BASE = os.getenv("GATEWAY_URL", "http://127.0.0.1:8080") + "/api"
instances = set()
password = secrets.token_hex(10)


def call(path, body=None, token=None, status=200, method=None):
    headers = {"Content-Type": "application/json", "X-User-Id": "999999", "X-User-Role": "ROLE_ADMIN"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(BASE + path, None if body is None else json.dumps(body).encode(),
                                 headers, method=method)
    try:
        response = urllib.request.urlopen(req, timeout=15)
    except urllib.error.HTTPError as error:
        response = error
    with response:
        if response.status != status:
            raise SystemExit(f"{path} 预期 {status}，实际 {response.status}: {response.read()[:300]}")
        if status < 300:
            if path.startswith("/vehicles"):
                instances.add(response.headers.get("X-Vehicle-Instance"))
            result = json.load(response)
            assert result["code"] == "SUCCESS", result
            return result["data"]


def register():
    user = {"username": "test_" + secrets.token_hex(6), "password": password, "role": "ROLE_ADMIN"}
    profile = call("/users/register", user, status=201)
    assert profile["role"] == "ROLE_USER" and "passwordHash" not in profile
    call("/users/register", user, status=409)
    call("/users/login", {**user, "password": "incorrect"}, status=401)
    token = call("/users/login", user)["token"]
    assert call("/users/me", token=token) == profile
    return token, user, profile["id"]


def wait_for(path, match):
    for _ in range(30):
        rows = [item for item in call(path, token=a) if match(item)]
        if rows:
            assert len(rows) == 1
            return rows[0]
        time.sleep(1)
    raise SystemExit("等待异步结果超时 " + path)


call("/vehicles", status=401)
call("/vehicles", token="invalid", status=401)
call("/users/register", {"username": "x", "password": "1"}, status=400)
a, user, owner = register()
b, _, other = register()
call("/admin/settings", token=a, status=403)
call("/users/me", {"nickname": "验收用户"}, a, method="PUT")
assert call("/users/me", token=a)["nickname"] == "验收用户"
new = secrets.token_hex(12)
call("/users/password", {"oldPassword": password, "newPassword": new}, a, method="PUT")
call("/users/login", user, status=401)
a = call("/users/login", {**user, "password": new})["token"]
print("[PASS] 注册、重复冲突、改密、JWT、伪造身份拦截")
if "auth" in sys.argv:
    sys.exit(0)

car = {"plateNumber": "浙A" + secrets.token_hex(3), "brand": "Demo", "ownerId": other}
vehicle = call("/vehicles", car, a, 201)
assert vehicle["ownerId"] == owner
vid = vehicle["id"]
detail = f"/vehicles/{vid}"
call(detail, car, a, method="PUT")
if "scaling" in sys.argv:
    for _ in range(12):
        assert call(detail, token=a)["id"] == vid
    assert instances == {"vehicle-1", "vehicle-2"}, instances
    print("[PASS] 双实例共享车辆数据", sorted(instances))
    sys.exit(0)
assert call("/vehicles", token=b) == []
events = f"/driving-events/vehicle/{vid}"
alerts = f"/alerts/vehicle/{vid}"
report = f"/driving-reports/vehicle/{vid}/monthly?month=2026-11"
carbon = f"/carbon/reports/vehicle/{vid}"
event = dict(vehicleId=vid, occurredAt="2026-11-15T12:00:00", distanceKm=100,
             fuelLiters=10, energyKwh=20, maxSpeedKph=130)
month = dict(vehicleId=vid, month="2026-11")
for path in [detail, events, alerts, report, carbon, carbon + "/monthly?month=2026-11"]:
    call(path, token=b, status=403)
call("/driving-events", event, b, 403)
call("/carbon/reports", month, b, 403)
call(detail, car, b, 403, "PUT")
call(detail, token=b, status=403, method="DELETE")
print("[PASS] 车辆归属及五类资源跨用户访问拦截")
if "authorization" in sys.argv:
    sys.exit(0)

call("/driving-events", event, a, 201)
call("/driving-events", {**event, "occurredAt": "2026-12-01T00:00:00", "maxSpeedKph": 80}, a, 201)
assert len(call(events, token=a)) == 2
alert = wait_for(alerts, lambda row: row["alertType"] == "HIGH_SPEED")
assert alert["status"] == "PENDING"
wait_for("/users/notifications", lambda row: row["alertId"] == alert["id"])
assert not call("/users/notifications", token=b)
change = "/alerts/" + str(alert["id"])
call(change, {"status": "ACKNOWLEDGED"}, b, 403, "PATCH")
call(change, {"status": "RESOLVED"}, a, 409, "PATCH")
for state in ["ACKNOWLEDGED", "RESOLVED"]:
    assert call(change, {"status": state}, a, method="PATCH")["status"] == state
print("[PASS] 异常驾驶、异步告警、站内通知、状态流转")
summary = call(report, token=a)
assert summary["tripCount"] == 1 and summary["score"] == 98, summary
for _ in range(2):
    result = call("/carbon/reports", month, a, 201)
    assert result["co2Kg"] == 34.72, result
assert len(call(carbon, token=a)) == 1
stored = call(carbon + "/monthly?month=2026-11", token=a)
assert stored == result, (stored, result)
print("[PASS] 月界过滤、驾驶评分 98、碳排 34.720 kg、重复生成仅一条")
call(detail, token=a, method="DELETE")
call(detail, token=a, status=404)
print("[PASS] 车辆归档")

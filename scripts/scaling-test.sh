#!/bin/bash

GATEWAY_URL="${GATEWAY_URL:-http://127.0.0.1:8080}"
PLATE="浙A$(date +%s)" # 使用时间戳作为唯一车牌号，避免数据冲突
PASS=0
FAIL=0

echo "========================================"
echo "🚀 开始执行扩缩容验证脚本"
echo "测试车辆车牌号: $PLATE"
echo "========================================"

# 1. 获取 Token
TOKEN=$(curl -s -X POST $GATEWAY_URL/api/users/login -H "Content-Type: application/json" -d '{"username":"user","password":"123456"}' | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])")

if [ -z "$TOKEN" ]; then
    echo "❌ 登录失败，无法获取 Token，退出脚本。"
    exit 1
fi
echo "✅ 登录成功，已获取 Token"

# 2. 单实例基线：创建车辆
echo -e "\n👉 [阶段 1] 单实例基线：创建车辆"
RESP=$(curl -s -X POST $GATEWAY_URL/api/vehicles -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d "{\"plateNumber\":\"$PLATE\",\"brand\":\"SCALING_TEST\"}")
VEHICLE_ID=$(echo $RESP | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])")

if [ -n "$VEHICLE_ID" ]; then
    echo "✅ 车辆创建成功，ID: $VEHICLE_ID"
    PASS=$((PASS+1))
else
    echo "❌ 车辆创建失败，返回内容: $RESP"
    exit 1
fi

# 3. 双实例查询（假设此时你已经手动扩容启动了 2 号实例）
echo -e "\n👉 [阶段 2] 双实例运行：查询刚才创建的车辆"
echo "⚠️ 请确保此时 vehicle-service-2 已经启动！等待 5 秒..."
sleep 5

GET_RESP=$(curl -s -X GET $GATEWAY_URL/api/vehicles/$VEHICLE_ID -H "Authorization: Bearer $TOKEN")
GET_PLATE=$(echo $GET_RESP | python3 -c "import sys, json; print(json.load(sys.stdin)['plateNumber'])")

if [ "$GET_PLATE" == "$PLATE" ]; then
    echo "✅ 双实例查询成功，车牌号匹配: $GET_PLATE"
    PASS=$((PASS+1))
else
    echo "❌ 查询失败，期望: $PLATE, 实际: $GET_PLATE"
    FAIL=$((FAIL+1))
fi

# 4. 停止原实例并读写（假设此时你已经手动停止了 1 号实例）
echo -e "\n👉 [阶段 3] 停止原实例：请确保此时 vehicle-service-1 已经停止！等待 5 秒..."
sleep 5

# 查询原记录
GET_RESP=$(curl -s -X GET $GATEWAY_URL/api/vehicles/$VEHICLE_ID -H "Authorization: Bearer $TOKEN")
GET_PLATE=$(echo $GET_RESP | python3 -c "import sys, json; print(json.load(sys.stdin)['plateNumber'])")
if [ "$GET_PLATE" == "$PLATE" ]; then
    echo "✅ 停止原实例后，剩余实例成功读取原车辆记录"
    PASS=$((PASS+1))
else
    echo "❌ 读取原记录失败"
    FAIL=$((FAIL+1))
fi

# 写入新记录
echo "-> 尝试写入第二条记录..."
NEW_PLATE="浙B$(date +%s)"
RESP2=$(curl -s -X POST $GATEWAY_URL/api/vehicles -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d "{\"plateNumber\":\"$NEW_PLATE\",\"brand\":\"SCALING_TEST_B\"}")
VEHICLE_ID2=$(echo $RESP2 | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])")
if [ -n "$VEHICLE_ID2" ]; then
    echo "✅ 剩余实例成功写入新记录，ID: $VEHICLE_ID2"
    PASS=$((PASS+1))
else
    echo "❌ 写入新记录失败"
    FAIL=$((FAIL+1))
fi

# 5. 恢复并缩容（假设此时你已经恢复了 1 号实例，并停止了 2 号实例）
echo -e "\n👉 [阶段 4] 恢复并缩容：请确保此时 1 号实例已恢复，2 号实例已停止！等待 5 秒..."
sleep 5

# 核对两条记录
echo "-> 核对第一条记录..."
GET1=$(curl -s -X GET $GATEWAY_URL/api/vehicles/$VEHICLE_ID -H "Authorization: Bearer $TOKEN" | python3 -c "import sys, json; print(json.load(sys.stdin)['plateNumber'])")
echo "-> 核对第二条记录..."
GET2=$(curl -s -X GET $GATEWAY_URL/api/vehicles/$VEHICLE_ID2 -H "Authorization: Bearer $TOKEN" | python3 -c "import sys, json; print(json.load(sys.stdin)['plateNumber'])")

if [ "$GET1" == "$PLATE" ] && [ "$GET2" == "$NEW_PLATE" ]; then
    echo "✅ 缩容后，两条记录均成功读取，数据一致"
    PASS=$((PASS+1))
else
    echo "❌ 缩容后核对数据失败"
    FAIL=$((FAIL+1))
fi

echo "========================================"
if [ "$FAIL" -eq 0 ]; then
    echo "🎉 扩缩容验证全部通过！(共 $PASS 项)"
    exit 0
else
    echo "🚨 存在失败项！"
    exit 1
fi

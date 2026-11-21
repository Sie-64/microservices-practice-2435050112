#!/bin/bash

# ========================================================
# 自动化鉴权测试脚本
# 覆盖：未登录拦截、登录发Token、正常访问、越权拦截
# ========================================================

GATEWAY_URL="http://localhost:8080"
PASS=0
FAIL=0

echo "========================================"
echo "🚀 开始执行微服务网关鉴权自动化测试"
echo "========================================"

# 1. 未登录访问受保护接口，应失败 (预期 401)
echo "👉 [1/4] 测试未登录访问受保护接口..."
STATUS=$(curl -s -o /dev/null -w "%{http_code}" $GATEWAY_URL/api/vehicles/1)
if [ "$STATUS" -eq 401 ]; then
    echo "✅ 验证通过：未登录被拦截 (状态码 401)"
    PASS=$((PASS+1))
else
    echo "❌ 验证失败：预期 401，实际 $STATUS"
    FAIL=$((FAIL+1))
fi
echo "----------------------------------------"

# 2. 登录获取 Token
echo "👉 [2/4] 测试登录获取 Token..."
LOGIN_RES=$(curl -s -X POST $GATEWAY_URL/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"123456"}')
# 使用 python3 提取 token
TOKEN=$(echo $LOGIN_RES | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])" 2>/dev/null)

if [ -n "$TOKEN" ]; then
    echo "✅ 验证通过：成功获取 Token (${TOKEN:0:15}...)"
    PASS=$((PASS+1))
else
    echo "❌ 验证失败：未能获取 Token，返回内容：$LOGIN_RES"
    FAIL=$((FAIL+1))
    # 如果连 Token 都拿不到，后面的测试没意义，直接退出
    exit 1
fi
echo "----------------------------------------"

# 3. 携带 Token 访问受保护接口，应成功 (预期 200)
echo "👉 [3/4] 测试携带 Token 访问受保护接口..."
STATUS=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer $TOKEN" $GATEWAY_URL/api/vehicles/2)
if [ "$STATUS" -eq 200 ]; then
    echo "✅ 验证通过：合法请求成功放行 (状态码 200)"
    PASS=$((PASS+1))
else
    echo "❌ 验证失败：预期 200，实际 $STATUS"
    FAIL=$((FAIL+1))
fi
echo "----------------------------------------"

# 4. 使用低权限 Token 访问管理接口，应失败 (预期 403)
echo "👉 [4/4] 测试越权访问管理接口..."
STATUS=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer $TOKEN" $GATEWAY_URL/api/admin/settings)
if [ "$STATUS" -eq 403 ]; then
    echo "✅ 验证通过：越权访问被拦截 (状态码 403)"
    PASS=$((PASS+1))
else
    echo "❌ 验证失败：预期 403，实际 $STATUS"
    FAIL=$((FAIL+1))
fi

echo "========================================"
if [ "$FAIL" -eq 0 ]; then
    echo "🎉 所有测试通过！ (共 $PASS 项)"
    exit 0
else
    echo "🚨 测试存在失败项！ (通过 $PASS 项，失败 $FAIL 项)"
    exit 1
fi
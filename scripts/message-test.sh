#!/bin/bash

echo "========================================"
echo "🚀 开始执行 RabbitMQ 异步消息链路自动化测试"
echo "========================================"

# 1. 发送一个告警请求，触发生产者的消息
echo "👉 步骤 1: 发起告警请求，触发消息生产..."
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8083/api/alerts \
  -H "Content-Type: application/json" \
  -d '{"vehicleId":2,"alertType":"自动化测试告警","level":2}')

if [ "$RESPONSE" -eq 200 ]; then
    echo "✅ 告警接口调用成功 (HTTP 200)"
else
    echo "❌ 告警接口调用失败 (HTTP $RESPONSE)"
    exit 1
fi

# 等待 2 秒，给 RabbitMQ 和消费者一点时间处理
sleep 2

# 2. 检查生产者日志
echo -e "\n👉 步骤 2: 检查生产者是否发送消息..."
PRODUCER_LOG=$(docker compose logs alert-service --tail=30 | grep "生产者发送消息成功" | tail -n 1)
if [ -n "$PRODUCER_LOG" ]; then
    echo "✅ 生产者日志验证通过:"
    echo "   $PRODUCER_LOG"
else
    echo "❌ 未找到生产者的发送日志！"
    exit 1
fi

# 3. 检查消费者日志
echo -e "\n👉 步骤 3: 检查消费者是否接收并处理消息..."
CONSUMER_LOG=$(docker compose logs user-service --tail=30 | grep "消费者收到消息" | tail -n 1)
if [ -n "$CONSUMER_LOG" ]; then
    echo "✅ 消费者日志验证通过:"
    echo "   $CONSUMER_LOG"
else
    echo "❌ 未找到消费者的接收日志！"
    exit 1
fi

echo -e "\n========================================"
echo "🎉 测试通过：消息从生产到消费链路完全贯通！"

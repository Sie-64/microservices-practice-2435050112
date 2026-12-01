# 微服务领域事件设计说明

## 1. 业务场景描述
在智驾伴侣系统中，当车辆触发告警（如漏电、碰撞）时，`alert-service` 需要将告警信息落库，并通知车主。为了防止通知服务（如短信、App推送）网络延迟或宕机拖垮告警核心链路，我们采用 **RabbitMQ 进行异步解耦**。告警落库后，直接发送一条领域事件，立刻给前端返回成功；`user-service` 监听该事件，异步执行通知车主的逻辑。

## 2. 事件元数据
- **事件名称**：`AlertCreatedEvent`（告警已创建事件）
- **生产者服务**：`alert-service`
- **消费者服务**：`user-service`
- **消息交换机 (Exchange)**：`alert.topic.exchange`（Topic 类型，支持按路由键模糊匹配）
- **消息队列 (Queue)**：`user.alert.notification.queue`（队列名包含业务含义）
- **路由键 (Routing Key)**：`alert.created.notify`

## 3. 消息 JSON 示例

当发生一条一级（level=1）的漏电告警时，投递到 RabbitMQ 的消息体如下：

```json
{
  "eventId": "a7b8c9d0-1234-5678-90ab-cdef12345678",
  "eventTime": "2026-12-01T10:00:00Z",
  "vehicleId": 2,
  "alertType": "碰撞",
  "level": 2,
  "message": "您的车辆浙A11111触发了二级碰撞告警，请立即查看！"
}
```

## 4. 可靠性处理说明
- **消息持久化**：Exchange、Queue 和 Message 均设置为持久化，防止 RabbitMQ 重启导致消息丢失。
- **消费者手动 ACK**：消费者处理成功后手动确认，若处理失败则进入死信队列或重试。

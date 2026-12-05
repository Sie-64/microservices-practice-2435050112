# 微服务领域事件设计说明

## 1. 业务场景描述
在智驾伴侣系统中，当车辆触发告警时，`alert-service` 需要将告警信息落库，并通知车主。为了防止通知逻辑网络延迟或宕机拖垮核心告警链路，本项目采用 **RabbitMQ 进行异步解耦**。告警落库后，直接发送领域事件，`user-service` 监听该事件并异步执行通知逻辑。

## 2. 事件元数据
- **事件名称**：`AlertCreatedEvent`（告警已创建事件）
- **生产者服务**：`alert-service`
- **消费者服务**：`user-service`
- **消息交换机 (Exchange)**：`alert.exchange`（Topic 类型）
- **消息队列 (Queue)**：`alert.notification.queue`（包含明确的业务含义）
- **路由键 (Routing Key)**：`alert.created`

## 3. 消息 JSON 示例

当发生一条二级（level=2）的碰撞告警时，投递到 RabbitMQ 的消息体如下：

```json
{
  "vehicleId": 2,
  "alertType": "碰撞",
  "level": 2,
  "message": "车辆ID:2 触发了告警类型:碰撞"
}
```

## 4. 可靠性处理说明
- **消息持久化**：交换机与队列均配置为持久化，防止 RabbitMQ 重启丢消息。
- **异常捕获**：生产者发送异常时仅记录日志，不影响告警落库；消费者处理异常时具备重试机制。

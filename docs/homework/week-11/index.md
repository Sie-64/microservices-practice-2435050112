# 第11周作业：RabbitMQ 领域事件与异步解耦

## 1. 设计领域事件

### 实现思路
- **业务场景**：告警创建后，异步发送通知。
- **解耦方式**：`alert-service` 作为生产者，在告警落库后，向 RabbitMQ 的 `alert.exchange` 发送 `AlertCreatedEvent` 消息。`user-service` 作为消费者，监听 `alert.notification.queue` 队列，收到消息后模拟发送通知。
- **事件定义**：队列名称包含 `alert.notification` 业务前缀，避免了无意义的 `test` 队列。

### 运行命令与结果
- 启动服务：`docker compose up -d --build`
- 发送告警触发事件：`curl -i -X POST http://localhost:8083/api/alerts ...`
- 结果：生产者日志打印“发送消息成功”，消费者日志打印“收到消息”，消息链路验证通过。

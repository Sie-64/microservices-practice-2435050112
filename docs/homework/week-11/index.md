# 第11周作业：RabbitMQ 领域事件与异步解耦

## 1. 设计领域事件

### 实现思路
- **业务场景**：告警创建后，异步发送通知。
- **解耦方式**：`alert-service` 作为生产者，在告警落库后，向 RabbitMQ 的 `alert.topic.exchange` 发送 `AlertCreatedEvent` 消息。`user-service` 作为消费者，监听 `user.alert.notification.queue` 队列，收到消息后模拟发送通知。
- **事件定义**：队列名称包含 `user.alert.notification` 业务前缀，避免了毫无意义的 `test` 队列。

### 运行命令与结果
（后续实现代码后补充）

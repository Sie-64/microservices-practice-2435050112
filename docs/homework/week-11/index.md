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

## 2. 集成 RabbitMQ

### 实现思路
- **基础设施**：在 `compose.yaml` 中引入 `rabbitmq:4.3.6-management` 容器。
- **生产者**：`alert-service` 注入 `RabbitTemplate`，将告警信息转为字符串发送至 Topic 交换机。
- **消费者**：`user-service` 使用 `@RabbitListener` 监听队列。
- **可靠性处理**：在 `application.yml` 中配置了 `spring.rabbitmq.listener.simple.retry`，开启消费者重试机制。测试时故意抛出异常，日志成功打印重试错误。

### 运行命令与结果
- 运行：`docker compose up -d --build`
- 结果：日志显示 `[x] 生产者发送消息成功`；消费者日志显示收到消息；故意抛出异常后，服务自动重试 3 次并报错。

## 3. 可观察证据

### 实现思路
- **队列证据**：通过 RabbitMQ 管理后台（`http://localhost:15672`）直接查看 `alert.notification.queue` 的状态，证明队列存在且正常接收路由过来的消息。
- **日志证据**：通过 `docker compose logs` 截取 `alert-service` 和 `user-service` 的终端日志，证明消息发送成功、消费处理成功，验证异步解耦链路完全贯通。

### 运行命令与结果
- 登录 RabbitMQ 管理界面（guest/guest），在 Queues 标签页确认队列存在。
- 触发一次告警请求后，终端日志分别打印出：
  - `[x] 生产者发送消息成功: 车辆ID:2 触发了告警类型:碰撞`
  - `[x] 消费者收到消息: 车辆ID:2 触发了告警类型:碰撞`
  - `[√] 已向车主发送通知短信！`
- 证据完整，消息链路闭环验证通过。

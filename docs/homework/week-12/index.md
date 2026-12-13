# 第12周作业：微服务实例扩容与验证

## 1. 扩容对象与方案

### 1.1 扩容对象职责与验证接口
- **Service 名称**：`vehicle-service`（车辆服务）
- **Service 职责**：负责车辆档案信息的查询与新增管理。
- **数据库**：`vehicle_db`（MySQL）。
- **验证接口**：
  - 创建车辆：`POST /api/vehicles`（需要携带网关鉴权 Token）。
  - 查询车辆：`GET /api/vehicles/{id}`（需要携带网关鉴权 Token）。

### 1.2 三个阶段的部署方式
- **单实例阶段**：启动 `vehicle-service-1`，占用宿主机端口 8082。
- **双实例阶段**：同时启动 `vehicle-service-1`（8082）和 `vehicle-service-2`（8086）。
- **恢复单实例阶段**：停止 `vehicle-service-2`，仅保留 `vehicle-service-1` 运行。

### 1.3 架构关系图

```mermaid
graph TD
    Client[客户端] -->|HTTP 请求| Gateway[API 网关 :8080]
    Gateway -->|路由分发| Nacos[Nacos 注册中心]
    Nacos -.->|负载均衡| V1[vehicle-service-1 :8082]
    Nacos -.->|负载均衡| V2[vehicle-service-2 :8086]
    V1 -->|读写| DB[(vehicle_db)]
    V2 -->|读写| DB
```

### 1.4 关键问题分析
- **为什么两个实例需要访问同一份业务数据？**
  应用实例扩容的目的是为了分摊高并发请求压力（水平扩展）。但业务数据是全局的，如果两个实例各自连接不同的数据库（或数据未同步），就会出现“在实例 A 创建的车，在实例 B 查不到”的数据不一致问题。因此，必须让两个实例共享同一个 `vehicle_db`，保证数据强一致性。
- **数据库连接数如何变化？**
  单实例时，假设 HikariCP 连接池最大连接数为 10。扩容为双实例后，总最大连接数可能翻倍至 20。如果实例无限扩容，会对数据库造成巨大的连接数压力。这通常需要在数据库前面引入代理（如 ProxySQL）或对连接池进行合理配置。

## 2. 多实例配置

### 实现思路
- **配置位置**：根目录 `compose.yaml`。
- **关键修改**：
  1. 删除了原有单实例的固定 `container_name`，以防止容器名冲突。
  2. 定义 `vehicle-service-1` 映射宿主机 8082 端口，`vehicle-service-2` 映射宿主机 8086 端口。
  3. 两个实例均依赖 `mysql-vehicle` 容器，共享 `vehicle_db` 数据。
  4. 网关路由配置为 `uri: lb://vehicle-service`，基于 Nacos 服务名进行动态负载均衡。

### 扩容命令与结果
- 启动命令：`docker compose up -d vehicle-service-1 vehicle-service-2`
- 验证结果：`docker compose ps` 显示两个实例均为 `Up`；Nacos 控制台显示 `vehicle-service` 有 2 个健康实例（IP 不同）。

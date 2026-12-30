# 智驾伴侣 · Smart Drive Companion

智驾伴侣是一个面向车主的微服务后端。车主注册后添加车辆、录入行程，可以查看异常驾驶告警、确认处理结果，并按月查看驾驶评分和碳排放量。项目提供 HTTP API 和命令行验收脚本，适合用两个账号演示车辆数据隔离。

[运行项目](#快速运行) · [架构](#系统架构) · [手动演示](#手动演示) · [结果](#验证与实测结果) · [设计决策](#开发过程与设计决策)

## 快速运行

准备 JDK 21、Maven 3.9、Docker Compose v2、Bash、curl 和 Python 3.9 或更新版本。编译目标及容器运行时为 Java 17。建议 Docker 分配至少 6 GiB 内存。首次运行需要下载依赖和镜像，Apple Silicon 上的 Nacos 使用 amd64 模拟，可能需要数分钟。

在包含根 `pom.xml` 和 `compose.yaml` 的目录运行以下命令。

```bash
bash scripts/start.sh
bash scripts/verify-business.sh
```

启动脚本依据 `.env.example` 补齐本地 `.env`，生成随机 JWT 密钥和数据库密码，执行 Maven 测试及打包，再构建镜像。每个业务服务等待自己的 MySQL 通过 TCP 执行 `SELECT 1`。先启动网关、用户和首个车辆实例，再启动第二个车辆实例和告警服务，最后启动驾驶和碳排服务。看到五个业务服务与车辆双实例的健康检查通过后即可验收。各次验收使用新账号，保留测试数据，建议在独立环境运行。

| 入口 | 用途 |
|---|---|
| [网关健康检查](http://127.0.0.1:8080/actuator/health) | HTTP 200 且 status 为 UP |
| [Nacos 控制台](http://127.0.0.1:18080) | 在 COURSE_GROUP 查看服务和车辆双实例 |
| [RabbitMQ 管理页](http://127.0.0.1:25672) | 查看业务队列及死信队列，本地演示账号为 guest / guest |

Compose 默认项目名为 `smartdrive`，与原 `lesson` 数据卷隔离。不要同时运行占用相同端口的旧栈。Nacos 还使用本机 8848 和 9848。业务容器、MySQL 和 AMQP 使用 Docker 内网。保留 `.env` 并避免提交，其中的数据库密码需与已有卷匹配。

```bash
docker compose ps
docker compose logs --tail 80 gateway-service user-service
bash scripts/stop.sh           # 停止服务并保留数据
docker compose up -d           # 复用已有镜像和卷
bash scripts/smoke-test.sh
```

## 系统架构

```mermaid
flowchart TB
    Client[脚本或 API 客户端] --> Gateway[Gateway · JWT]
    Gateway --> User[用户]
    Gateway --> Vehicle[车辆 × 2]
    Gateway --> Driving[驾驶行为]
    Gateway --> Alert[告警]
    Gateway --> Carbon[碳排]
    Driving -->|校验车主| Vehicle
    Alert -->|校验车主| Vehicle
    Carbon -->|历史报告权限| Vehicle
    Carbon -->|月度汇总| Driving
    Driving -.->|Violation| Q1([RabbitMQ 异常队列])
    Q1 -.-> Alert
    Alert -.->|Created| Q2([RabbitMQ 通知队列])
    Q2 -.-> User
    Gateway --- Nacos[Nacos 服务发现]
    Nacos -.->|动态配置| User
```

Spring Boot 3.2.4、Spring Cloud 2023.0.1 和 Spring Cloud Alibaba 2023.0.1.0 提供基础框架。网关通过 `lb://` 路由到 Nacos 注册的实例。服务间同步查询使用 OpenFeign 和 Spring Cloud LoadBalancer，跨库业务关系通过 ID 和接口表达。每个业务服务只写自己的 MySQL 8.4 数据库。

| 模块 | 数据库与主要表 | 负责的决策 |
|---|---|---|
| gateway-service | 无 | 验证 JWT，覆盖客户端传来的身份头，转发请求 |
| user-service | user_db · users、notifications | 账号唯一性、BCrypt 密码校验、签发 JWT、站内通知 |
| vehicle-service | vehicle_db · vehicles | 车辆归属、可见范围、归档，两实例共享同一数据库 |
| driving-behavior-service | driving_db · driving_events | 行程校验、按月统计、评分、异常识别 |
| alert-service | alert_db · alerts | 手动及自动告警、事件去重、状态流转 |
| carbon-service | carbon_db · carbon_reports | 汇总能耗、计算碳排、按车辆和月份更新报告 |

### 代码导航

- [根构建](pom.xml) 聚合六个可部署服务和 [common](common/src/main/java/com/zjgsu/zxy/common)。公共模块提供 API 响应、异常映射、身份读取、Feign 配置和消息契约，无独立进程。
- [services](services) 内按职责组织代码。Controller 处理 HTTP 输入输出，Service 执行业务判断，Repository 通过 Spring Data JPA 访问实体。车辆和账号使用专门的输入、输出模型，避免请求直接决定车主、角色或密码哈希。
- [scripts](scripts) 存放部署与验收工具。[monolith](monolith) 与 [独立告警原型](docs/archive-alert-service) 保留演进历史，不参与根构建。阶段性作业见 [docs/homework](docs/homework)。

### 身份与数据归属

注册仅创建 ROLE_USER。用户名允许 3–32 位英文字母、数字和下划线，密码至少 8 个字符、最多 72 字节。数据库对用户名加唯一约束。登录后 JWT 包含用户名、用户 ID、角色、签发和过期时间，默认有效期 24 小时。

[网关过滤器](services/gateway-service/src/main/java/com/zjgsu/zxy/gatewayservice/filter/AuthFilter.java) 放行注册和登录的 POST 请求。其余业务路由验证签名，重写 `X-User-Id` 和 `X-User-Role`。Feign 调用继续传递身份。[车辆服务](services/vehicle-service/src/main/java/com/zjgsu/zxy/vehicleservice/service/VehicleService.java) 从身份信息取车主 ID，普通用户只能访问自己的车。管理员角色可跨车主访问，项目不预置管理员密码。无归属的旧车不会自动绑定到新账号。

### 一次异常行程如何变成站内通知

```mermaid
sequenceDiagram
    participant C as 车主经网关
    participant D as 驾驶服务
    participant V as 车辆服务
    participant M as RabbitMQ
    participant A as 告警服务
    participant U as 用户服务
    C->>D: 提交行程
    D->>V: 按当前身份查询车辆
    V-->>D: 车辆及车主 ID
    D->>D: 保存行程并提交事务
    D->>M: Violation
    D-->>C: 201 返回行程
    M->>A: 消费异常事件
    A->>A: 去重并提交 PENDING 告警
    A->>M: Created
    M->>U: 保存车主站内通知
    C->>A: 确认并处理告警
```

[消息契约](common/src/main/java/com/zjgsu/zxy/common/Messaging.java) 定义两条持久队列。`drive.violations.v1` 使用“行程 ID + 异常类型”去重，同一行程可触发多种告警。`drive.notifications.v1` 以告警 ID 去重。两处均以数据库唯一约束兜底。消费最多尝试三次，失败后进入对应的 `.dead` 队列。处理轨迹为 `PENDING → ACKNOWLEDGED → RESOLVED`，跳过确认步骤会返回 409。通知为站内记录，没有接入短信平台。

### 评分与碳排计算

[驾驶服务](services/driving-behavior-service/src/main/java/com/zjgsu/zxy/drivingbehavior/service/DrivingBehaviorService.java) 采用月初含、下月初不含的时间区间。单次行程最高车速超过 120 km/h 触发 3 级告警，急加速或急刹车达到 3 次分别触发 2 级告警。演示阈值可用 `driving.speed-kph`、`driving.harsh-count` 配置。评分使用整月累计次数。

```text
驾驶评分 = max(0, 100 − min(30, 急加速次数 × 2)
                     − min(30, 急刹车次数 × 3)
                     − min(20, 超速行程数 × 2))
碳排放量 (kg) = 燃油量 (L) × 2.31 + 用电量 (kWh) × 0.581
```

[碳排服务](services/carbon-service/src/main/java/com/zjgsu/zxy/carbonservice/service/CarbonReportService.java) 通过 Feign 获取月度汇总，使用 BigDecimal 四舍五入保留三位小数。系数为课程演示配置。新增行程后再次生成报告会更新同车同月的原记录。

## 手动演示

下面的 Bash 示例注册一个随机账号，创建车辆并录入一次超速行程。后续请求都经过网关。登录返回的令牌在 `data.token` 中，旧的固定演示账号已取消。

```bash
api=http://127.0.0.1:8080/api
json='Content-Type: application/json'
credentials=$(python3 -c 'import secrets,json;print(json.dumps(dict(username="demo_"+secrets.token_hex(5),password=secrets.token_hex(12))))')
curl -fsS -H "$json" -d "$credentials" "$api/users/register"
token=$(curl -fsS -H "$json" -d "$credentials" "$api/users/login" |
  python3 -c 'import sys,json;print(json.load(sys.stdin)["data"]["token"])')
auth="Authorization: Bearer $token"
id=$(curl -fsS -H "$json" -H "$auth" -d '{"plateNumber":"浙A12345","brand":"Demo"}' "$api/vehicles" |
  python3 -c 'import sys,json;print(json.load(sys.stdin)["data"]["id"])')
curl -fsS -H "$json" -H "$auth" -d "{
  \"vehicleId\":$id, \"occurredAt\":\"2026-11-15T12:00:00\",
  \"distanceKm\":100, \"fuelLiters\":10, \"energyKwh\":20, \"maxSpeedKph\":130
}" "$api/driving-events"
curl -fsS -H "$auth" "$api/driving-reports/vehicle/$id/monthly?month=2026-11"
curl -fsS -H "$auth" -H "$json" -d "{\"vehicleId\":$id,\"month\":\"2026-11\"}" "$api/carbon/reports"
curl -fsS -H "$auth" "$api/alerts/vehicle/$id"
curl -fsS -H "$auth" "$api/users/notifications"
```

告警及通知由消息消费者写入，首次查询为空时可稍后重试。正常业务响应包含 `code`、`message`、`data`。参数错误、未认证、无权访问、资源不存在、数据冲突与依赖不可用分别对应 HTTP 400、401、403、404、409、503。排障时先检查 HTTP 状态码，框架或网关产生的错误体可能不同。

### 接口索引

以下路径均相对于 `/api`。`{id}` 表示对应资源的主键。

| 方法及路径 | 输入或用途 |
|---|---|
| POST `/users/register`、`/users/login` | username、password |
| GET / PUT `/users/me` | 查看个人资料，修改时传 nickname |
| PUT `/users/password` | oldPassword、newPassword |
| GET `/users/notifications` | 当前用户的站内通知 |
| GET / POST `/vehicles` | 列出可见车辆，创建时传 plateNumber、brand |
| GET / PUT / DELETE `/vehicles/{id}` | 详情、更新、归档 |
| POST `/driving-events` | 行程见上例，可增加 harshAccelerationCount、harshBrakingCount |
| GET `/driving-events/vehicle/{id}` | 按时间倒序查看行程 |
| GET `/driving-reports/vehicle/{id}/monthly?month=2026-11` | 月度汇总和评分 |
| POST `/alerts` | 手动告警，传 vehicleId、alertType、level（1–3） |
| GET `/alerts/vehicle/{id}` | 查询车辆告警 |
| PATCH `/alerts/{id}` | 传 status，依次为 ACKNOWLEDGED、RESOLVED |
| POST `/carbon/reports` | 传 vehicleId、month，生成或更新 |
| GET `/carbon/reports/vehicle/{id}` | 查询历史报告 |
| GET `/carbon/reports/vehicle/{id}/monthly?month=2026-11` | 查询已保存的单月报告 |

## 验证与实测结果

本地采用 JDK 21、Maven 3.9.16 编译，Docker 中运行 Java 17、Nacos 3.2.4、MySQL 8.4.11 和 RabbitMQ 4.3.6。在独立项目副本中从空数据卷、无 `.env`、无 `target` 的状态依次执行 `bash scripts/start.sh` 和 `bash scripts/verify-business.sh`。仅通过 `COMPOSE_PROJECT_NAME` 隔离测试环境，保留本机 Maven 依赖及 Docker 基础镜像缓存。两条命令均返回 0，12 项 Maven 测试全部通过，14 个容器重启次数均为 0。

| 验证命令 | 本次结果 |
|---|---|
| `mvn test` | 用户 2、车辆 1、驾驶 4、告警 2、碳排 3。包含重复事件只生成一条告警的测试 |
| `bash scripts/smoke-test.sh` | 网关、五个业务服务及车辆双实例健康检查通过 |
| `bash scripts/auth-test.sh` | 重复用户名 409，错误密码和无效 JWT 401，伪造管理员头无效，修改密码后原密码失效 |
| `bash scripts/verify-business.sh` | 两账号隔离、行程入库、自动告警、站内通知、告警处理、月报、归档均通过 |
| `bash scripts/scaling-test.sh` | 同一车辆由 vehicle-1 与 vehicle-2 分别返回 |
| `bash scripts/verify-discovery.sh --failover` | 停止第二实例后单实例重试成功，恢复后重新观察到两个实例。此命令会临时停启第二个车辆容器，仅用于独立演示环境 |

[验收脚本](scripts/verify_business.py) 使用第二个账号尝试访问第一个账号的车辆、行程、告警、驾驶月报和碳排报告，验证 403。它写入 11 月 15 日与 12 月 1 日零点两条行程。11 月只计一次超速，得分 98。10 L 燃油和 20 kWh 电量得到 10 × 2.31 + 20 × 0.581 = **34.720 kg**。连续生成两次后仅保留一条，回读数据和生成结果逐字段相同。

## 开发过程与设计决策

| 实际问题 | 采取的措施与取舍 |
|---|---|
| 原登录逻辑只识别两个固定账号，查用户返回模拟字符串 | 注册写入 users，登录查询真实账号。客户端传入 role 或 ownerId 都不能改变当前身份 |
| 控制器直接查全部车辆，知道编号即可查看数据 | 车辆服务集中判断归属。查询其他服务保存的数据也要验证车辆权限，因此车辆服务不可用时相关操作会受影响 |
| 部分服务取发现列表的第一个实例 | 改为声明式 Feign 调用并透传身份。停机实测出现过一次请求超时，实例列表更新存在延迟，调用方需处理短暂失败 |
| 行程写入、告警和通知的响应时间互相影响 | 车辆权限必须同步确认，后续通知允许延迟。事务提交后发布消息，消费端独立去重 |
| 首次运行双实例同时建表 | 先等待车辆实例一的健康检查成功，再启动实例二。课程环境仍使用 Hibernate update |
| 月末查询把下月零点也算入本月 | 改为左闭右开的时间区间，并在验收中添加边界行程 |
| 报告回读时间与生成时间相差不到一微秒 | Java 时间精度高于 MySQL DATETIME(6)，写入前统一截断到微秒，保留完整响应比对 |

## 排障与边界

- 冷启动期间曾出现登录探测 HTTP 500 和 Nacos 查询超时，脚本自动重试后恢复。请等待启动脚本成功退出再开始验收。若持续失败或返回 503，检查 Nacos 中的 COURSE_GROUP 和 `docker compose logs --tail 80`。服务完成注册后可能仍需等待实例列表刷新。若内存紧张，先释放 Docker 资源。
- 站内通知迟迟未到时，检查 RabbitMQ 队列、死信数量及 `docker compose logs alert-service user-service`。数据库提交和消息发送之间仍有失败窗口，目前没有本地消息表或自动补偿。
- 本地演示依赖受信任的 Docker 内网，Nacos 使用教学配置。不要将内部端口直接暴露到公网。改密后已签发的 JWT 仍可使用至过期。用户服务监听 `COURSE_GROUP/user-service-dev.yaml` 中的 `app.jwt.expire-time`（毫秒），本次未验证动态变更。
- 车辆删除采用归档，相关数据保留。旧车辆的 owner_id 为空时普通账号不可见。接入已有数据库前应备份并核实归属。生产部署还需要版本化迁移、服务间身份验证和令牌撤销机制。

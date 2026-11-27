## 1. 配置中心接入

### 实现思路

- **数据抽取**：将 `user-service` 中的 JWT 过期时间（非敏感配置）抽取到 Nacos Config 中。
- **多环境设计**：通过 `spring.profiles.active=dev` 区分环境，Data ID 命名规则为 `${spring.application.name}-${spring.profiles.active}.yaml`（如 `user-service-dev.yaml`）。
- **动态刷新**：在读取配置的 `JwtUtil` 和 `ConfigTestController` 上添加 `@RefreshScope` 注解，使得在 Nacos 中修改配置后，服务无需重启即可生效。
- **安全说明**：数据库密码等敏感信息依然保留在本地 `.env` 中，不迁移至 Nacos。

### 运行命令与结果

- 启动服务：`docker compose up -d --build user-service`
- 运行测试：`bash scripts/config-test.sh`
- 结果：脚本先读取 Nacos 中的初始值 `86400000`，再将配置更新为 `999999`。脚本通过网关再次请求接口，成功返回了最新配置值，证明动态刷新功能正常。

### 配置约定

| 项目 | 值 |
| --- | --- |
| Nacos 地址 | `localhost:8848`（容器内为 `nacos:8848`） |
| Data ID | `user-service-dev.yaml` |
| Group | `COURSE_GROUP` |
| 配置项 | `app.jwt.expire-time` |

## 2. 多环境配置

### 实现思路

- **隔离策略**：在 Nacos 中创建了 `user-service-dev.yaml` 和 `user-service-test.yaml` 两个配置文件，通过 Data ID 的后缀来区分环境。
- **切换机制**：在服务本地配置中，通过修改 `spring.profiles.active=dev` 或 `test`，即可在启动时拉取对应环境的配置。
- **配置清单**：详细的 Data ID、Group 及用途已记录在 `docs/configuration.md` 中。
- **安全原则**：敏感数据保留在本地 `.env` 中，未提交至 Git，也未上传至 Nacos。

### 运行命令与结果

- 本地开发时，保持 `spring.profiles.active=dev`，服务读取 86400000ms。
- 若需要测试环境，修改为 `test` 并重启服务，服务将自动拉取 `user-service-test.yaml` 中的 3600000ms。

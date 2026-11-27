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

## 3. 动态配置验证

### 实现思路

- **动态刷新机制**：在 `ConfigTestController` 类上添加 `@RefreshScope` 注解，并使用 `@Value` 注入 Nacos 中的 `app.jwt.expire-time` 配置。
- **验证方法**：`scripts/config-test.sh` 先通过网关获取初始配置，再调用 Nacos 3 配置 API 将 `app.jwt.expire-time` 从 `86400000` 更新为 `999999`，随后持续请求配置接口并比对返回值，整个过程不会重新打包或重启服务。
- **鉴权处理**：由于配置查询接口经过网关，脚本会先调用登录接口获取 JWT，再携带令牌读取动态配置。
- **安全说明**：涉及密码等敏感信息不在 Nacos 中配置，防止配置中心被攻破导致泄露。

### 运行命令与结果

- 运行脚本：`bash scripts/config-test.sh`
- 结果验证：
  1. 脚本首次请求获取配置值为 `86400000`。
  2. 脚本将 Nacos 中的 `expire-time` 修改为 `999999` 并发布。
  3. 脚本再次请求，成功获取到最新值 `999999`，证明服务无需重启即可动态读取配置。

## 4. 安全配置

### 设计思路

- **敏感信息隔离**：将数据库 Root 密码、Nacos 鉴权 Token 等敏感配置从 `compose.yaml` 中抽离，统一放入根目录的 `.env` 文件中。
- **防泄露机制**：在 `.gitignore` 中强制忽略 `.env`，确保 Git 永远不追踪真实密钥。
- **模板化引导**：提供 `.env.example` 占位符模板，方便其他开发者克隆代码后，能清晰知道需要配置哪些环境变量。
- **容器化注入**：在 `docker compose up` 时，由 Docker 自动读取 `.env` 文件并注入到容器的环境变量中，实现安全解耦。

### 运行命令与验证结论

- 复制模板：`cp .env.example .env`
- 填入真实密码后执行：`docker compose up -d`，所有微服务正常启动，证明环境变量注入成功。
- 执行 `git status`，确认 `.env` 未出现在未跟踪文件列表中，证明安全隔离生效。

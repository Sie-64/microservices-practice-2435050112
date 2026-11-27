# 微服务 Nacos Config 配置清单

## 1. 配置管理清单

| 所属服务 | Data ID | Group | 环境 | 用途说明 |
| :--- | :--- | :--- | :--- | :--- |
| user-service | `user-service-dev.yaml` | `COURSE_GROUP` | 开发环境 (dev) | 用于本地开发调试，JWT Token 过期时间设置为 24 小时 (86400000ms)。 |
| user-service | `user-service-test.yaml` | `COURSE_GROUP` | 测试环境 (test) | 用于自动化测试与演示，JWT Token 过期时间缩短为 1 小时 (3600000ms)。 |

## 2. 环境切换说明

- 在 `application.yml` 中通过 `spring.profiles.active` 切换环境。
- 通过 `spring.config.import` 动态加载对应环境的配置：`optional:nacos:${spring.application.name}-${spring.profiles.active}.yaml?group=COURSE_GROUP`。
- 敏感信息（如数据库密码、Nacos 鉴权 Token）不写入 Nacos，依然保留在本地 `.env` 中。

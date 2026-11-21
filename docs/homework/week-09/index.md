## 1. API Gateway

### 实现思路
- 新增 `gateway-service`，统一对外端口为 `8080`。
- 配置了 3 条核心路由，分别转发至 `vehicle-service`、`alert-service` 和 `user-service`，使用 `lb://` 实现负载均衡。
- 保留 `/actuator/health` 作为健康检查入口。
- 编写了 `AuthFilter` 全局过滤器，对请求进行统一 Token 鉴权，并放行了健康检查接口。

### 运行命令与结果
- 健康检查：`curl -i http://localhost:8080/actuator/health` -> 返回 200 OK。
- 路由验证：通过 8080 端口成功访问后端服务接口。
- 拦截验证：未携带 Token 请求 `/api/alerts`，返回 401 Unauthorized。

## 2. 认证服务

### 实现思路
- 在 `user-service` 中实现了 `/api/users/login` 登录接口。
- 密码使用 `BCryptPasswordEncoder` 进行加密存储与校验，拒绝明文。
- 登录成功后，使用 JJWT 签发包含 `role`（ROLE_USER / ROLE_ADMIN）的 Token。
- 在 `gateway-service` 的 `AuthFilter` 中解析 JWT 并提取角色，实现接口级 RBAC 鉴权（如访问 `/api/admin/**` 必须具备 ROLE_ADMIN，否则返回 403）。

### 运行命令与结果
- **登录**：POST `/api/users/login` 成功返回 JWT Token。
- **鉴权**：携带 Token 访问 `/api/vehicles/2` 成功返回 200。
- **越权拦截**：携带普通用户 Token 访问 `/api/admin/settings`，网关成功拦截并返回 403 Forbidden。

## 3. 网关鉴权与安全隔离

### 实现思路
- **统一拦截**：未携带 Token 访问受保护接口，网关返回 401。
- **角色校验**：网关从 JWT 中提取 `role`，拦截非管理员对 `/api/admin/**` 的访问，返回 403。
- **防伪造覆盖**：网关在向下游透传身份时，会强制清除客户端可能伪造的自定义请求头（如 `X-User-Role`），并重新注入从 JWT 解析出的真实角色。
- **防绕过网关**：下游微服务（如 user-service）不对外暴露端口，仅在 Docker Compose 的内部网络中被网关调用，外部请求无法绕过网关直接访问下游。

### 运行命令与结果
- **正常拦截**：无 Token 访问 401；普通 Token 越权访问 403。
- **伪造测试**：带普通 Token 且伪造 `X-User-Role: ROLE_ADMIN` 请求头，网关依然成功剥离伪造头，返回 403。

# 认证与安全架构

## 认证流程
1. 客户端调用 `/api/users/login` 并携带账号密码。
2. `user-service` 校验 BCrypt 加密的密码，签发 JWT（包含用户名与角色）。
3. 客户端后续请求在 Header 中携带 `Authorization: Bearer <JWT>`。
4. 网关 `AuthFilter` 拦截请求，解析 JWT 并校验签名及有效期。

## 角色权限
- `ROLE_USER`：可访问普通业务接口（如 `/api/vehicles/**`）。
- `ROLE_ADMIN`：可访问管理接口（如 `/api/admin/**`）。

## 网关路由表
- `/api/vehicles/**` -> `lb://vehicle-service`
- `/api/alerts/**` -> `lb://alert-service`
- `/api/users/**` -> `lb://user-service`
- `/api/admin/**` -> `lb://user-service` (需 ADMIN 权限)

## 安全隔离策略
- **身份伪造防御**：网关强制清除并覆写下游请求头 `X-User-Role`，防止客户端注入。
- **防绕过直连**：微服务仅运行在 Docker 内部网络，未在 `compose.yaml` 中映射端口给宿主机（或仅网关映射 8080），外部无法绕过网关直接访问。

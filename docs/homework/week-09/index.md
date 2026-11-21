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

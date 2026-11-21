package com.zjgsu.zxy.gatewayservice.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class AuthFilter implements GlobalFilter, Ordered {
    // 必须与 user-service 的 JwtUtil 使用完全相同的密钥。
    private static final Key SECRET_KEY = Keys.hmacShaKeyFor(
            "my-very-secret-key-which-needs-to-be-long-enough-12345"
                    .getBytes(StandardCharsets.UTF_8)
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 放行健康检查和登录接口。
        if (path.startsWith("/actuator/health") || path.equals("/api/users/login")) {
            return chain.filter(exchange);
        }

        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return unauthorized(exchange, "未携带 Token");
        }

        try {
            String rawToken = token.substring(7).trim();
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(rawToken)
                    .getBody();
            String role = claims.get("role", String.class);

            if (role == null || role.isBlank()) {
                return unauthorized(exchange, "Token 中缺少角色");
            }

            if (path.startsWith("/api/admin") && !"ROLE_ADMIN".equals(role)) {
                System.out.println(">>> 越权拦截：当前角色 " + role + " 无法访问 " + path);
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            // 覆盖客户端可能伪造的角色请求头，再向后端透传可信角色。
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .headers(headers -> headers.set("X-User-Role", role))
                    .build();
            return chain.filter(exchange.mutate().request(request).build());
        } catch (Exception exception) {
            return unauthorized(exchange, "Token 无效或已过期");
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        System.out.println(">>> 网关拦截：" + message);
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -100;
    }
}

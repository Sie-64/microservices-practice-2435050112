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
    private final Key key;

    public AuthFilter(@org.springframework.beans.factory.annotation.Value("${JWT_SECRET}") String secret) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 放行健康检查和登录接口。
        if (org.springframework.http.HttpMethod.POST.equals(exchange.getRequest().getMethod()) &&
                (path.equals("/api/users/login") || path.equals("/api/users/register"))) {
            return chain.filter(exchange);
        }

        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return unauthorized(exchange, "未携带 Token");
        }

        try {
            String rawToken = token.substring(7).trim();
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(rawToken)
                    .getBody();
            String role = claims.get("role", String.class);

            Number uid = claims.get("uid", Number.class);
            if (uid == null || uid.longValue() <= 0 || role == null || role.isBlank()) {
                return unauthorized(exchange, "Token 中缺少角色");
            }

            if (path.startsWith("/api/admin") && !"ROLE_ADMIN".equals(role)) {
                System.out.println(">>> 越权拦截：当前角色 " + role + " 无法访问 " + path);
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            // 覆盖客户端可能伪造的角色请求头，再向后端透传可信角色。
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .headers(headers -> {
                        headers.set("X-User-Role", role);
                        headers.set("X-User-Id", uid.toString());
                    })
                    .build();
            return chain.filter(exchange.mutate().request(request).build());
        } catch (Exception exception) {
            return unauthorized(exchange, "Token 无效或已过期");
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        var response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        byte[] body = ("{\"code\":\"UNAUTHORIZED\",\"message\":\"" + message + "\",\"data\":null}")
                .getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}

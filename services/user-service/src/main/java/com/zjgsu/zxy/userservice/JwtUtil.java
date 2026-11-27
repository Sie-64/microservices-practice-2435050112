package com.zjgsu.zxy.userservice;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
@RefreshScope
public class JwtUtil {
    // 演示环境使用固定密钥，生产环境应改为配置中心管理。
    private static final String SECRET =
            "my-very-secret-key-which-needs-to-be-long-enough-12345";
    private static final Key SECRET_KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    @Value("${app.jwt.expire-time:86400000}")
    private long expirationTime;

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(SECRET_KEY)
                .compact();
    }

    public static Key getSecretKey() {
        return SECRET_KEY;
    }
}

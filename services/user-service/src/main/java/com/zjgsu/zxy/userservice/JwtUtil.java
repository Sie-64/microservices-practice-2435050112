package com.zjgsu.zxy.userservice;

import com.zjgsu.zxy.userservice.entity.Account;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Date;

@Component
@org.springframework.cloud.context.config.annotation.RefreshScope
public class JwtUtil {
    @Value("${JWT_SECRET}") private String secret;
    @Value("${app.jwt.expire-time:86400000}") private long lifetime;

    public String issue(Account account) {
        var now = new Date();
        return Jwts.builder().setSubject(account.username())
                .claim("uid", account.id()).claim("role", account.role())
                .setIssuedAt(now).setExpiration(new Date(now.getTime() + lifetime))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                .compact();
    }
}

package com.zjgsu.zxy.userservice.controller;

import com.zjgsu.zxy.userservice.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class AuthController {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtUtil jwtUtil;

    // 密文对应明文：user / 123456。
    private final String userHash =
            "$2y$10$y.YHyL/iZdM264g6RbQCAuai6BLAuO31aQBvEMbt7plZMQkYHYuW.";
    // 密文对应明文：admin / admin123。
    private final String adminHash =
            "$2y$10$dJy4OUq6WbR41wtCIy57Su7CKH/qfOfLo/WvuAOqI1CPwd59ydJt2";

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || password == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }

        if ("admin".equals(username) && encoder.matches(password, adminHash)) {
            return buildLoginResponse(username, "ROLE_ADMIN");
        }
        if ("user".equals(username) && encoder.matches(password, userHash)) {
            return buildLoginResponse(username, "ROLE_USER");
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
    }

    private Map<String, String> buildLoginResponse(String username, String role) {
        return Map.of(
                "token", jwtUtil.generateToken(username, role),
                "role", role
        );
    }
}

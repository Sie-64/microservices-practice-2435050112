package com.zjgsu.zxy.userservice.service;

import com.zjgsu.zxy.common.Actor;
import com.zjgsu.zxy.userservice.JwtUtil;
import com.zjgsu.zxy.userservice.entity.Account;
import com.zjgsu.zxy.userservice.repository.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class UserService {
    public record Credentials(String username, String password) {}
    public record Profile(Long id, String username, String nickname, String role) {
        Profile(Account a) { this(a.id(), a.username(), a.nickname(), a.role()); }
    }
    public record Login(String token, String role) {}
    public record Rename(String nickname) {}
    public record Password(String oldPassword, String newPassword) {}

    private final Accounts accounts;
    private final JwtUtil jwt;
    private final Notices notices;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(Accounts accounts, JwtUtil jwt, Notices notices) {
        this.accounts = accounts;
        this.jwt = jwt;
        this.notices = notices;
    }

    private String hash(String password) {
        if (password == null || password.isBlank() || password.length() < 8 ||
                password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("密码至少 8 个字符且不超过 72 字节");
        return encoder.encode(password);
    }

    @Transactional
    public Profile register(Credentials input) {
        if (input.username() == null || !input.username().matches("[a-zA-Z0-9_]{3,32}"))
            throw new IllegalArgumentException("用户名须为 3 至 32 位字母、数字或下划线");
        if (accounts.findByUsername(input.username()).isPresent())
            throw new ResponseStatusException(CONFLICT, "用户名已存在");
        return new Profile(accounts.saveAndFlush(new Account(input.username(), hash(input.password()))));
    }

    public Login login(Credentials input) {
        Account a = accounts.findByUsername(input.username())
                .filter(Account::enabled)
                .filter(user -> input.password() != null && encoder.matches(input.password(), user.hash()))
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "用户名或密码错误"));
        return new Login(jwt.issue(a), a.role());
    }

    private Account current() {
        return accounts.findById(Actor.current().id()).filter(Account::enabled)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "账号不可用"));
    }

    public Profile profile() { return new Profile(current()); }

    @Transactional
    public Profile rename(Rename request) {
        if (request.nickname() == null || request.nickname().isBlank() || request.nickname().length() > 50)
            throw new IllegalArgumentException("昵称长度为 1 至 50");
        Account a = current();
        a.rename(request.nickname().strip());
        return new Profile(a);
    }

    @Transactional
    public void changePassword(Password input) {
        Account a = current();
        if (input.oldPassword() == null || !encoder.matches(input.oldPassword(), a.hash()))
            throw new ResponseStatusException(FORBIDDEN, "原密码错误");
        a.changePassword(hash(input.newPassword()));
    }

    public java.util.List<com.zjgsu.zxy.userservice.entity.Notice> notifications() {
        return notices.findByOwnerIdOrderByIdDesc(current().id());
    }
}

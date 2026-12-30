package com.zjgsu.zxy.userservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 32)
    private String username;
    @Column(nullable = false)
    private String passwordHash;
    private String nickname;
    private String role = "ROLE_USER";
    private boolean enabled = true;
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
    private java.time.LocalDateTime updatedAt = createdAt;

    protected Account() {}
    public Account(String username, String hash) {
        this.username = this.nickname = username;
        passwordHash = hash;
    }
    @PreUpdate void touch() { updatedAt = java.time.LocalDateTime.now(); }
    public Long id() { return id; }
    public String username() { return username; }
    public String role() { return role; }
    public String nickname() { return nickname; }
    public String hash() { return passwordHash; }
    public boolean enabled() { return enabled; }
    public void rename(String value) { nickname = value; }
    public void changePassword(String hash) { passwordHash = hash; }
}

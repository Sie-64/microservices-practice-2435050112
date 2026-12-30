package com.zjgsu.zxy.userservice.repository;

import com.zjgsu.zxy.userservice.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Accounts extends JpaRepository<Account, Long> {
    java.util.Optional<Account> findByUsername(String username);
}

package com.zjgsu.zxy.userservice.repository;

import com.zjgsu.zxy.userservice.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Notices extends JpaRepository<Notice, Long> {
    boolean existsByAlertId(Long alertId);
    java.util.List<Notice> findByOwnerIdOrderByIdDesc(Long ownerId);
}

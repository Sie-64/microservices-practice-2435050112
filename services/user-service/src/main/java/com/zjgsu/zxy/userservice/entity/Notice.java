package com.zjgsu.zxy.userservice.entity;

import jakarta.persistence.*;
import com.zjgsu.zxy.common.Messaging.Created;

@Entity
@Table(name = "notifications")
public class Notice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true, nullable = false)
    public Long alertId;
    public Long vehicleId;
    public Long ownerId;
    public String alertType;
    public java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    protected Notice() {}
    public Notice(Created event) {
        alertId = event.alertId();
        vehicleId = event.vehicleId();
        ownerId = event.ownerId();
        alertType = event.type();
    }
}


package com.zjgsu.zxy.alertservice.entity;

import jakarta.persistence.*;

// @Entity：声明这是一个 JPA 实体类
// Spring Data JPA 会将它映射为数据库中的表
@Entity

// @Table：指定数据库表名为 alerts
@Table(name = "alerts")
public class Alert {

    // @Id：声明该字段为主键（Primary Key）
    @Id

    // @GeneratedValue：指定主键生成策略
    // IDENTITY：使用数据库自增策略生成 ID
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String eventId;
    public void setEventId(String value) { eventId = value; }
    public String getEventId() { return eventId; }

    // @Column：配置数据库字段
    // nullable = false：该字段不能为空（NOT NULL）
    @Column(nullable = false)
    private Long vehicleId;

    // 告警类型
    // 对应数据库中的 alertType 字段，不能为空
    @Column(nullable = false)
    private String alertType;

    // 告警等级
    // Integer 对应 Java 整数类型，对应数据库中的整数列
    @Column(nullable = false)
    private Integer level;

    // 告警状态
    // 没有设置 nullable = false，默认允许为空
    private String status;

    // Getter 和 Setter：
    // Getter：获取对象属性值
    // Setter：修改对象属性值

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

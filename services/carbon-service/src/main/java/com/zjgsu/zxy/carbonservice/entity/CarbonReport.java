
package com.zjgsu.zxy.carbonservice.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 声明这是一个 JPA 实体类，映射到数据库表
@Entity

// 指定数据库表名为 carbon_reports
// uniqueConstraints：设置联合唯一约束
// vehicle_id 和 report_month 两个字段的组合不能重复
@Table(
        name = "carbon_reports",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"vehicle_id", "report_month"}
        )
)
public class CarbonReport {

    // 主键
    @Id

    // 使用数据库自增策略生成主键 ID
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 车辆 ID
    // name：指定数据库字段名为 vehicle_id
    // nullable = false：该字段不能为空
    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    // 月份，例如 2026-12
    // name：数据库字段名为 report_month
    // length = 7：字符串长度限制为 7
    @Column(name = "report_month", nullable = false, length = 7)
    private String month;

    // 总行驶里程，单位：公里（km）
    // BigDecimal：用于精确表示十进制数值
    // precision = 12：总精度为 12 位数字
    // scale = 3：小数部分保留 3 位
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal totalDistanceKm;

    // 燃油消耗量，单位：升（L）
    // 总精度 12 位，小数部分 3 位
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal fuelLiters;

    // 电能消耗量，单位：千瓦时（kWh）
    // 总精度 12 位，小数部分 3 位
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal energyKwh;

    // 二氧化碳排放量，单位：千克（kg）
    // 总精度 12 位，小数部分 3 位
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal co2Kg;

    // 碳排放计算时间
    // LocalDateTime：表示日期和时间，不包含时区信息
    @Column(nullable = false)
    private LocalDateTime calculatedAt;

    // Getter：获取属性值
    // Setter：设置属性值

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

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public BigDecimal getTotalDistanceKm() {
        return totalDistanceKm;
    }

    public void setTotalDistanceKm(BigDecimal totalDistanceKm) {
        this.totalDistanceKm = totalDistanceKm;
    }

    public BigDecimal getFuelLiters() {
        return fuelLiters;
    }

    public void setFuelLiters(BigDecimal fuelLiters) {
        this.fuelLiters = fuelLiters;
    }

    public BigDecimal getEnergyKwh() {
        return energyKwh;
    }

    public void setEnergyKwh(BigDecimal energyKwh) {
        this.energyKwh = energyKwh;
    }

    public BigDecimal getCo2Kg() {
        return co2Kg;
    }

    public void setCo2Kg(BigDecimal co2Kg) {
        this.co2Kg = co2Kg;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }
}

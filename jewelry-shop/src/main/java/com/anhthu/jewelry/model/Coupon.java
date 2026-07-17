package com.anhthu.jewelry.model;

import jakarta.persistence.*;

@Entity
@Table(name = "coupons")
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer couponId;

    @Column(unique = true, nullable = false)
    private String code; // Ví dụ: GIAM50K, TANTHUHO

    private Double discountAmount; // Số tiền giảm. VD: 50000
    private Double minOrderAmount; // Đơn tối thiểu để được áp dụng. VD: 200000
    private Integer usageLimit; // Số lần sử dụng còn lại
    private boolean active = true; // Trạng thái mã (Bật/Tắt)

    // Getters và Setters
    public Integer getCouponId() { return couponId; }
    public void setCouponId(Integer couponId) { this.couponId = couponId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }
    public Double getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(Double minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    public Integer getUsageLimit() { return usageLimit; }
    public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
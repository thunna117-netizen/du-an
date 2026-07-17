package com.anhthu.jewelry.repository;

import com.anhthu.jewelry.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Integer> {
    // Hàm tìm kiếm mã giảm giá theo tên mã
    Coupon findByCode(String code);
}
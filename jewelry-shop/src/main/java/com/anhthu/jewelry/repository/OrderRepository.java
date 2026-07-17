package com.anhthu.jewelry.repository;

import com.anhthu.jewelry.model.Order;
import com.anhthu.jewelry.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Dòng này là thứ Boss đang thiếu
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // Hàm lấy danh sách đơn hàng của một User
    List<Order> findByUserOrderByOrderDateDesc(User user);

    // Hàm tính doanh thu
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'Đã thanh toán online' OR o.status = 'Hoàn thành'")
    Double calculateTotalRevenue();

    // Hàm kiểm tra xem user đã mua product này chưa (dùng cho tính năng đánh giá)
    @Query("SELECT COUNT(o) > 0 FROM Order o JOIN o.orderDetails od WHERE o.user = :user AND od.product.productId = :productId AND (o.status = 'Đã thanh toán online' OR o.status = 'Hoàn thành' OR o.status = 'Đã giao')")
    boolean existsByUserAndProductAndCompletedStatus(@org.springframework.data.repository.query.Param("user") User user, @org.springframework.data.repository.query.Param("productId") Integer productId);
}
package com.anhthu.jewelry.controller;

import com.anhthu.jewelry.model.Order;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.OrderRepository;
import com.anhthu.jewelry.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/my-orders")
public class CustomerOrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. Hiển thị danh sách lịch sử đơn hàng của khách
    @GetMapping("")
    public String showMyOrders(Model model, Principal principal) {
        if (principal == null) return "redirect:/login"; // Chưa đăng nhập thì đá về trang login

        String username = principal.getName();
        User currentUser = userRepository.findByUsername(username);

        if (currentUser != null) {
            List<Order> orders = orderRepository.findByUserOrderByOrderDateDesc(currentUser);
            model.addAttribute("orders", orders);
        }
        return "my-orders";
    }

    // 2. Xử lý yêu cầu hủy đơn hàng từ khách
    @PostMapping("/cancel")
    public String cancelOrder(@RequestParam("orderId") Integer orderId,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (principal == null) return "redirect:/login";

        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "❌ Đơn hàng không tồn tại!");
            return "redirect:/my-orders";
        }

        // Hàng rào bảo mật: Kiểm tra xem đơn hàng này có đúng là của người đang đăng nhập không
        if (!order.getUser().getUsername().equals(principal.getName())) {
            redirectAttributes.addFlashAttribute("error", "❌ Bạn không có quyền can thiệp vào đơn hàng này!");
            return "redirect:/my-orders";
        }

        // Ràng buộc nghiệp vụ: Chỉ cho phép hủy khi trạng thái chứa cụm từ "Chờ xác nhận"
        if (order.getStatus() != null && order.getStatus().contains("Chờ xác nhận")) {
            order.setStatus("Đã hủy"); // Chuyển trạng thái đơn
            orderRepository.save(order);
            redirectAttributes.addFlashAttribute("message", "✅ Đã hủy đơn hàng #" + orderId + " thành công!");
        } else {
            redirectAttributes.addFlashAttribute("error", "❌ Không thể hủy đơn hàng này vì đơn đã được Admin xử lý hoặc đang giao đi!");
        }

        return "redirect:/my-orders";
    }
}
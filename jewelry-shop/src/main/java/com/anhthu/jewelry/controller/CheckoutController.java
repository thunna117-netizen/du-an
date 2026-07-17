package com.anhthu.jewelry.controller;

import com.anhthu.jewelry.model.Order;
import com.anhthu.jewelry.model.OrderDetail;
import com.anhthu.jewelry.model.Product;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.OrderDetailRepository;
import com.anhthu.jewelry.repository.OrderRepository;
import com.anhthu.jewelry.repository.ProductRepository;
import com.anhthu.jewelry.repository.UserRepository;
import com.anhthu.jewelry.service.CartService;
import com.anhthu.jewelry.service.VNPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.anhthu.jewelry.model.Coupon;
import com.anhthu.jewelry.repository.CouponRepository;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.Date;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private CartService cartService;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderDetailRepository orderDetailRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VNPayService vnPayService;

    @Autowired
    private CouponRepository couponRepository;

    @GetMapping("")
    public String showCheckoutPage(Model model, HttpSession session) {
        if (cartService.getCount() == 0) return "redirect:/shop";

        double totalAmount = cartService.getAmount();
        double discount = 0;
        double finalAmount = totalAmount;

        // Kiểm tra xem có mã nào đang được áp dụng không
        Coupon appliedCoupon = (Coupon) session.getAttribute("appliedCoupon");
        if (appliedCoupon != null) {
            discount = appliedCoupon.getDiscountAmount();
            finalAmount = totalAmount - discount;
            if (finalAmount < 0) finalAmount = 0; // Tránh việc tổng tiền bị âm
            model.addAttribute("appliedCoupon", appliedCoupon);
        }

        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("discount", discount);
        model.addAttribute("finalAmount", finalAmount); // Tiền khách thực trả
        return "checkout";
    }

    @PostMapping("/process")
    public String processCheckout(@RequestParam("shippingAddress") String shippingAddress,
                                  @RequestParam("phoneNumber") String phoneNumber,
                                  @RequestParam("paymentMethod") String paymentMethod,
                                  RedirectAttributes redirectAttributes,
                                  HttpSession session,
                                  Principal principal) {

        if (cartService.getCount() == 0) return "redirect:/shop";

        // ==========================================
        // BƯỚC 1: KIỂM TRA TỒN KHO TRƯỚC KHI CHỐT ĐƠN
        // ==========================================
        for (var item : cartService.getItems()) {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product == null) {
                redirectAttributes.addFlashAttribute("error", "❌ Có sản phẩm không tồn tại trong hệ thống!");
                return "redirect:/checkout";
            }
            if (product.getStockQuantity() < item.getQuantity()) {
                redirectAttributes.addFlashAttribute("error", "❌ Rất tiếc! Sản phẩm '" + product.getProductName() + "' chỉ còn " + product.getStockQuantity() + " chiếc trong kho.");
                return "redirect:/checkout";
            }
        }

        // ==========================================
        // BƯỚC 2: TẠO ĐƠN HÀNG VÀ ÁP DỤNG MÃ GIẢM GIÁ
        // ==========================================
        Order order = new Order();
        order.setOrderDate(new Date());

        double finalAmount = cartService.getAmount();
        Coupon appliedCoupon = (Coupon) session.getAttribute("appliedCoupon");

        if (appliedCoupon != null) {
            finalAmount = finalAmount - appliedCoupon.getDiscountAmount(); // Trừ tiền mã giảm giá
            if (finalAmount < 0) finalAmount = 0; // Đảm bảo tiền không bị âm

            // Cập nhật lại số lượt sử dụng của mã
            appliedCoupon.setUsageLimit(appliedCoupon.getUsageLimit() - 1);
            couponRepository.save(appliedCoupon);
        }

        order.setTotalAmount(finalAmount); // ĐÃ SỬA: LƯU SỐ TIỀN ĐÃ GIẢM XUỐNG DATABASE

        order.setStatus(paymentMethod.equals("VNPAY") ? "Chờ thanh toán online" : "Chờ xác nhận (COD)");
        order.setShippingAddress(shippingAddress);
        order.setPhoneNumber(phoneNumber);

        // Gắn User vào đơn hàng
        if (principal != null) {
            String username = principal.getName();
            User currentUser = userRepository.findByUsername(username);
            if (currentUser != null) {
                order.setUser(currentUser);
            }
        }

        orderRepository.save(order);

        // ==========================================
        // BƯỚC 3: LƯU CHI TIẾT ĐƠN & TỰ ĐỘNG TRỪ TỒN KHO
        // ==========================================
        for (var item : cartService.getItems()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            Product product = productRepository.findById(item.getProductId()).orElse(null);

            if (product != null) {
                detail.setProduct(product);
                detail.setPrice(item.getPrice());
                detail.setQuantity(item.getQuantity());
                orderDetailRepository.save(detail);

                // THỰC HIỆN TRỪ KHO BỞI VÌ ĐÃ ĐẶT HÀNG THÀNH CÔNG
                int newQuantity = product.getStockQuantity() - item.getQuantity();
                product.setStockQuantity(newQuantity);
                productRepository.save(product);
            }
        }

        // Chuyển hướng VNPay nếu khách chọn thanh toán online
        // VNPAY cũng sẽ nhận được số tiền finalAmount đã giảm giá cực kỳ đồng bộ
        if (paymentMethod.equals("VNPAY")) {
            String orderInfo = "ThanhToanDonHang_" + order.getOrderId();
            long amount = order.getTotalAmount().longValue();
            String paymentUrl = vnPayService.createPaymentUrl(amount, orderInfo);
            return "redirect:" + paymentUrl;
        }

        // Nếu COD thì dọn giỏ hàng và báo thành công
        cartService.clear();
        session.setAttribute("totalCount", 0);
        session.removeAttribute("appliedCoupon"); // ĐÃ THÊM: Dọn dẹp mã giảm giá khỏi phiên làm việc

        redirectAttributes.addFlashAttribute("message", "🎉 Đặt hàng thành công! Đơn hàng của bạn đang được xử lý.");
        return "redirect:/";
    }

    @GetMapping("/vnpay-return")
    public String vnpayReturn(@RequestParam("vnp_ResponseCode") String responseCode,
                              @RequestParam("vnp_OrderInfo") String orderInfo,
                              RedirectAttributes redirectAttributes,
                              HttpSession session) {

        if ("00".equals(responseCode)) {
            try {
                String[] parts = orderInfo.split("_");
                if (parts.length > 1) {
                    Integer orderId = Integer.parseInt(parts[1]);
                    Order order = orderRepository.findById(orderId).orElse(null);
                    if (order != null) {
                        order.setStatus("Đã thanh toán online");
                        orderRepository.save(order);
                    }
                }
            } catch (Exception e) {
                System.out.println("Lỗi khi cập nhật trạng thái đơn: " + e.getMessage());
            }

            cartService.clear();
            session.setAttribute("totalCount", 0);
            session.removeAttribute("appliedCoupon"); // ĐẢM BẢO XÓA MÃ SAU KHI VNPAY XONG
            redirectAttributes.addFlashAttribute("message", "💳 Thanh toán VNPay thành công! Cảm ơn bạn đã mua sắm.");
        } else {
            redirectAttributes.addFlashAttribute("message", "❌ Giao dịch bị hủy hoặc thất bại. Vui lòng thử lại!");
        }
        return "redirect:/";
    }

    @PostMapping("/apply-coupon")
    public String applyCoupon(@RequestParam("couponCode") String couponCode,
                              @RequestParam(value = "receiverName", required = false) String receiverName,
                              @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                              @RequestParam(value = "shippingAddress", required = false) String shippingAddress,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        // --- ĐÃ THÊM: ĐẨY NGƯỢC THÔNG TIN KHÁCH ĐÃ NHẬP QUAY LẠI GIAO DIỆN ---
        redirectAttributes.addFlashAttribute("receiverName", receiverName);
        redirectAttributes.addFlashAttribute("phoneNumber", phoneNumber);
        redirectAttributes.addFlashAttribute("shippingAddress", shippingAddress);
        // -----------------------------------------------------------------

        Coupon coupon = couponRepository.findByCode(couponCode);
        double cartTotal = cartService.getAmount();

        if (coupon == null || !coupon.isActive()) {
            redirectAttributes.addFlashAttribute("error", "❌ Mã giảm giá không hợp lệ hoặc đã hết hạn!");
        } else if (coupon.getUsageLimit() <= 0) {
            redirectAttributes.addFlashAttribute("error", "❌ Mã giảm giá này đã hết lượt sử dụng!");
        } else if (cartTotal < coupon.getMinOrderAmount()) {
            redirectAttributes.addFlashAttribute("error", "❌ Đơn hàng chưa đạt mức tối thiểu " + String.format("%.0f", coupon.getMinOrderAmount()) + "đ để áp dụng mã!");
        } else {
            session.setAttribute("appliedCoupon", coupon);
            redirectAttributes.addFlashAttribute("success", "✅ Đã áp dụng mã giảm giá thành công!");
        }
        return "redirect:/checkout";
    }
}
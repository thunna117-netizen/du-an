package com.anhthu.jewelry.controller;

import com.anhthu.jewelry.model.CartItem;
import com.anhthu.jewelry.model.Product;
import com.anhthu.jewelry.repository.ProductRepository;
import com.anhthu.jewelry.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart") // Đặt cái này ở đây để các đường dẫn bên dưới tự động thêm /cart ở đầu
public class CartController {

    // KẾT NỐI VỚI BỘ NÃO GIỎ HÀNG VÀ DATABASE
    @Autowired
    private CartService cartService;

    @Autowired
    private ProductRepository productRepository;

    // 1. HIỂN THỊ GIAO DIỆN GIỎ HÀNG
    @GetMapping("")
    public String viewCart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        model.addAttribute("totalCount", cartService.getCount());
        return "cart"; // Trỏ tới file cart.html
    }

    // 2. THÊM SẢN PHẨM VÀO GIỎ
    @GetMapping("/add")
    public String addToCart(@RequestParam("id") Integer id,
                            @RequestParam("quantity") int quantity,
                            HttpServletRequest request,
                            RedirectAttributes redirectAttributes,
                            HttpSession session) {

        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            CartItem item = new CartItem();
            item.setProductId(product.getProductId());
            item.setProductName(product.getProductName());

            // ==========================================
            // LOGIC LẤY GIÁ THỰC TẾ: CÓ SALE THÌ BÁN GIÁ SALE
            // ==========================================
            Double actualPrice = (product.getDiscountPrice() != null && product.getDiscountPrice() > 0)
                    ? product.getDiscountPrice()
                    : product.getPrice();
            item.setPrice(actualPrice);

            item.setQuantity(quantity);

            if (product.getImages() != null && !product.getImages().isEmpty()) {
                item.setImagePath(product.getImages().get(0).getImagePath());
            } else {
                item.setImagePath("https://via.placeholder.com/150");
            }

            cartService.add(item);

            // Cập nhật tổng số lượng vào Session toàn hệ thống
            session.setAttribute("totalCount", cartService.getCount());

            redirectAttributes.addFlashAttribute("message", "Đã thêm " + product.getProductName() + " vào giỏ hàng!");
        }

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/shop");
    }

    // 3. XÓA 1 MÓN KHỎI GIỎ
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable("id") Integer id, HttpSession session) {
        cartService.remove(id);
        // Cập nhật lại huy hiệu số lượng trên Navbar
        session.setAttribute("totalCount", cartService.getCount());
        return "redirect:/cart";
    }

    // 4. CẬP NHẬT SỐ LƯỢNG KHI KHÁCH BẤM TĂNG/GIẢM
    @PostMapping("/update")
    public String updateCart(@RequestParam("productId") Integer productId, @RequestParam("quantity") int quantity, HttpSession session) {
        cartService.update(productId, quantity);
        // Cập nhật lại huy hiệu số lượng trên Navbar
        session.setAttribute("totalCount", cartService.getCount());
        return "redirect:/cart";
    }

    // 5. XÓA SẠCH GIỎ HÀNG
    @GetMapping("/clear")
    public String clearCart(HttpSession session) {
        cartService.clear();
        // Giỏ hàng trống thì set badge về 0
        session.setAttribute("totalCount", 0);
        return "redirect:/cart";
    }
}
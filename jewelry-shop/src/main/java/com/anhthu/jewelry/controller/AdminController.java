package com.anhthu.jewelry.controller;

import com.anhthu.jewelry.model.*;
import com.anhthu.jewelry.repository.*;
import com.anhthu.jewelry.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    // ĐÃ SỬA: Tiêm thêm kho Coupon để không bị lỗi đỏ
    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private ReviewService reviewService;


    // ==========================================
    // TRANG CHỦ ADMIN - ĐÃ ĐỔ SỐ LIỆU THẬT 100%
    // ==========================================
    @GetMapping({"", "/dashboard"})
    public String dashboardPage(Model model) {
        // 1. Đếm tổng sản phẩm
        long totalProducts = productRepository.count();

        // 2. Đếm tổng số đơn hàng đã phát sinh
        long totalOrders = orderRepository.count();

        // 3. Đếm tổng số khách hàng đã đăng ký tài khoản
        long totalUsers = userRepository.count();

        // 4. Tính tổng doanh thu từ các đơn hàng thành công (VNPay hoặc COD thành công)
        Double totalRevenueCalc = orderRepository.calculateTotalRevenue();
        double totalRevenue = totalRevenueCalc != null ? totalRevenueCalc : 0.0;

        // 5. Lấy danh sách đơn hàng mới nhất hiển thị ở bảng phía dưới (Lấy tối đa 5 đơn gần nhất)
        List<Order> recentOrders = orderRepository.findAll();
        Collections.reverse(recentOrders); // Đảo ngược để đơn mới nhất lên đầu
        if (recentOrders.size() > 5) {
            recentOrders = recentOrders.subList(0, 5);
        }

        // 6. Xử lý tồn kho
        List<Product> lowStockProducts = productRepository.findLowStockProducts();
        model.addAttribute("lowStockCount", lowStockProducts.size());

        // Truyền tất cả đống số liệu thật này lên giao diện Thymeleaf
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("recentOrders", recentOrders);

        return "admin/dashboard";
    }

    // ==========================================
    // QUẢN LÝ DANH MỤC
    // ==========================================
    @GetMapping("/category/add")
    public String showAddCategoryForm() {
        return "admin/add-category";
    }

    @GetMapping("/category")
    public String listCategories(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        return "admin/categories";
    }

    @PostMapping("/category/add")
    public String saveCategory(@RequestParam("categoryName") String categoryName, RedirectAttributes redirectAttributes) {
        try {
            if (categoryName != null && !categoryName.trim().isEmpty()) {
                Category newCategory = new Category(categoryName);
                categoryRepository.save(newCategory);
                redirectAttributes.addFlashAttribute("success", "✅ Đã thêm danh mục '" + categoryName + "' thành công!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: Tên danh mục này có thể đã tồn tại!");
        }
        return "redirect:/admin/category";
    }

    @GetMapping("/category/edit/{id}")
    public String showEditCategoryForm(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "❌ Không tìm thấy danh mục này!");
            return "redirect:/admin/category";
        }
        model.addAttribute("category", category);
        return "admin/edit-category";
    }

    @PostMapping("/category/edit/{id}")
    public String updateCategory(@PathVariable("id") Integer id, @RequestParam("categoryName") String categoryName, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryRepository.findById(id).orElse(null);
            if (category != null && categoryName != null && !categoryName.trim().isEmpty()) {
                category.setCategoryName(categoryName);
                categoryRepository.save(category);
                redirectAttributes.addFlashAttribute("success", "✅ Đã cập nhật danh mục thành công!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: Tên danh mục này có thể đã trùng với danh mục khác!");
        }
        return "redirect:/admin/category";
    }

    @GetMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryRepository.findById(id).orElse(null);
            if (category != null) {
                if (category.getProducts() != null && !category.getProducts().isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", "❌ KHÔNG THỂ XÓA: Danh mục '" + category.getCategoryName() + "' đang chứa " + category.getProducts().size() + " sản phẩm!");
                } else {
                    categoryRepository.deleteById(id);
                    redirectAttributes.addFlashAttribute("success", "✅ Đã xóa danh mục '" + category.getCategoryName() + "' thành công!");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi hệ thống: Không thể xóa danh mục này!");
        }
        return "redirect:/admin/category";
    }

    // ==========================================
    // QUẢN LÝ SẢN PHẨM
    // ==========================================
    @GetMapping("/product")
    public String listProducts(Model model) {
        List<Product> products = productRepository.findAll();
        model.addAttribute("products", products);
        return "admin/products";
    }

    @GetMapping("/product/add")
    public String showAddProductForm(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        return "admin/add-product";
    }

    @PostMapping("/product/add")
    public String saveProduct(
            @RequestParam("productName") String productName,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam("price") Double price,
            @RequestParam(value = "discountPrice", required = false) Double discountPrice,
            @RequestParam("stockQuantity") Integer stockQuantity,
            @RequestParam("material") String material,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam("description") String description,
            @RequestParam("imageFiles") MultipartFile[] imageFiles,
            RedirectAttributes redirectAttributes) {
        try {
            Product product = new Product();
            product.setProductName(productName);
            product.setPrice(price);

            // ĐẶT Ở ĐÂY LÀ CHUẨN NHẤT NÈ BOSS:
            product.setDiscountPrice(discountPrice);

            product.setStockQuantity(stockQuantity);
            product.setMaterial(material);
            product.setBrand(brand);
            product.setDescription(description);

            Category category = categoryRepository.findById(categoryId).orElse(null);
            product.setCategory(category);

            // Phần xử lý ảnh nhiều file
            if (imageFiles != null && imageFiles.length > 0) {
                List<ProductImage> imageList = new ArrayList<>();
                Path uploadPath = Paths.get("src/main/resources/static/images/");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                
                for (MultipartFile file : imageFiles) {
                    String fileName = file.getOriginalFilename();
                    if (fileName != null && !fileName.isEmpty()) {
                        String newFileName = System.currentTimeMillis() + "_" + fileName.replaceAll(" ", "-");
                        try (InputStream inputStream = file.getInputStream()) {
                            Path filePath = uploadPath.resolve(newFileName);
                            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                        }
                        ProductImage productImage = new ProductImage();
                        productImage.setImagePath("/images/" + newFileName);
                        productImage.setProduct(product);
                        imageList.add(productImage);
                    }
                }
                product.setImages(imageList);
            }

            productRepository.save(product);
            redirectAttributes.addFlashAttribute("success", "✅ Đã đưa sản phẩm '" + productName + "' lên kệ thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Thêm sản phẩm thất bại! Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/product";
    }

    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            Product product = productRepository.findById(id).orElse(null);
            if (product != null) {
                String productName = product.getProductName();
                if (product.getImages() != null && !product.getImages().isEmpty()) {
                    for (ProductImage image : product.getImages()) {
                        try {
                            String fileName = image.getImagePath().replace("/images/", "");
                            Path filePath = Paths.get("src/main/resources/static/images/").resolve(fileName);
                            Files.deleteIfExists(filePath);
                        } catch (Exception e) {
                            System.out.println("⚠️ Không thể xóa file ảnh vật lý " + e.getMessage());
                        }
                    }
                }
                productRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "✅ Đã xóa vĩnh viễn sản phẩm '" + productName + "' thành công!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi hệ thống: Không thể xóa sản phẩm này!");
        }
        return "redirect:/admin/product";
    }

    @GetMapping("/product/edit/{id}")
    public String showEditProductForm(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "❌ Không tìm thấy sản phẩm này!");
            return "redirect:/admin/product";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/edit-product";
    }

    @PostMapping("/product/edit/{id}")
    public String updateProduct(
            @PathVariable("id") Integer id,
            @RequestParam("productName") String productName,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam("price") Double price,
            @RequestParam(value = "discountPrice", required = false) Double discountPrice,
            @RequestParam("stockQuantity") Integer stockQuantity,
            @RequestParam("material") String material,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam("description") String description,
            @RequestParam(value = "imageFiles", required = false) MultipartFile[] imageFiles,
            RedirectAttributes redirectAttributes) {
        try {
            Product product = productRepository.findById(id).orElse(null);
            if (product != null) {
                product.setProductName(productName);
                product.setPrice(price);

                // ĐẶT Ở ĐÂY LUÔN NÈ BOSS:
                product.setDiscountPrice(discountPrice);

                product.setStockQuantity(stockQuantity);
                product.setMaterial(material);
                product.setBrand(brand);
                product.setDescription(description);

                Category category = categoryRepository.findById(categoryId).orElse(null);
                product.setCategory(category);

                // Phần xử lý ảnh...
                if (imageFiles != null && imageFiles.length > 0 && imageFiles[0].getSize() > 0) {
                    // Xóa ảnh cũ khỏi thư mục vật lý
                    if (product.getImages() != null && !product.getImages().isEmpty()) {
                        for (ProductImage oldImg : product.getImages()) {
                            String oldFileName = oldImg.getImagePath().replace("/images/", "");
                            try {
                                Files.deleteIfExists(Paths.get("src/main/resources/static/images/").resolve(oldFileName));
                            } catch (Exception e) {}
                        }
                        product.getImages().clear();
                    } else {
                        product.setImages(new ArrayList<>());
                    }

                    // Lưu danh sách ảnh mới
                    for (MultipartFile file : imageFiles) {
                        String fileName = file.getOriginalFilename();
                        if (fileName != null && !fileName.isEmpty()) {
                            String newFileName = System.currentTimeMillis() + "_" + fileName.replaceAll(" ", "-");
                            Files.copy(file.getInputStream(), Paths.get("src/main/resources/static/images/").resolve(newFileName), StandardCopyOption.REPLACE_EXISTING);
                            ProductImage newImg = new ProductImage();
                            newImg.setImagePath("/images/" + newFileName);
                            newImg.setProduct(product);
                            product.getImages().add(newImg);
                        }
                    }
                }
                productRepository.save(product);
                redirectAttributes.addFlashAttribute("success", "✅ Đã cập nhật sản phẩm '" + productName + "' thành công!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Cập nhật thất bại: " + e.getMessage());
        }
        return "redirect:/admin/product";
    }

    // ==========================================
    // QUẢN LÝ ĐƠN HÀNG
    // ==========================================
    @GetMapping("/orders")
    public String listOrders(Model model) {
        List<Order> orders = orderRepository.findAll();
        Collections.reverse(orders);

        model.addAttribute("orders", orders);
        return "admin/orders";
    }

    @PostMapping("/orders/update-status")
    public String updateOrderStatus(@RequestParam("orderId") Integer orderId,
                                    @RequestParam("status") String status,
                                    RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId).orElse(null);
            if (order != null) {

                String currentStatus = order.getStatus();

                // 1. Chặn thao tác khi đơn đã chốt sổ
                if (currentStatus != null && (currentStatus.equals("Hoàn thành") || currentStatus.equals("Đã hủy"))) {
                    redirectAttributes.addFlashAttribute("error", "❌ Lỗi: Đơn hàng đã chốt sổ, không thể thay đổi!");
                    return "redirect:/admin/orders";
                }

                // 2. Kiểm tra logic chuyển tiếp trạng thái chặt chẽ
                if (currentStatus != null) {
                    if (status.equals("Đã hủy")) {
                        // Cho phép hủy ở mọi trạng thái (trừ khi đã chốt sổ ở trên)
                    } else if (currentStatus.contains("Chờ")) {
                        if (!status.equals("Đã xác nhận")) {
                            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: Đơn hàng '" + currentStatus + "' chỉ có thể chuyển sang 'Đã xác nhận'!");
                            return "redirect:/admin/orders";
                        }
                    } else if (currentStatus.equals("Đã xác nhận")) {
                        if (!status.equals("Đang giao")) {
                            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: Đơn hàng 'Đã xác nhận' chỉ có thể chuyển sang 'Đang giao'!");
                            return "redirect:/admin/orders";
                        }
                    } else if (currentStatus.equals("Đang giao")) {
                        if (!status.equals("Hoàn thành")) {
                            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: Đơn hàng 'Đang giao' chỉ có thể chuyển sang 'Hoàn thành'!");
                            return "redirect:/admin/orders";
                        }
                    }
                }

                order.setStatus(status);
                orderRepository.save(order);
                redirectAttributes.addFlashAttribute("success", "✅ Đã cập nhật trạng thái đơn hàng #" + orderId + " thành: " + status);
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi hệ thống khi cập nhật trạng thái!");
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/orders/print/{id}")
    public String printInvoice(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "❌ Không tìm thấy đơn hàng này!");
            return "redirect:/admin/orders";
        }
        model.addAttribute("order", order);
        return "admin/invoice";
    }

    // ==========================================
    // QUẢN LÝ NGƯỜI DÙNG
    // ==========================================
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findById(id).orElse(null);
            if (user != null) {
                if ("admin".equals(user.getUsername())) {
                    redirectAttributes.addFlashAttribute("error", "❌ Không thể xóa tài khoản Admin tối cao!");
                    return "redirect:/admin/users";
                }

                String fullName = user.getFullName();
                userRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "✅ Đã xóa tài khoản của '" + fullName + "' thành công!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ KHÔNG THỂ XÓA: Khách hàng này đã có lịch sử mua sắm trên hệ thống!");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/toggle-role")
    public String toggleUserRole(@RequestParam("userId") Integer userId, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            if ("admin".equals(user.getUsername())) {
                redirectAttributes.addFlashAttribute("error", "❌ Không thể hạ quyền của tài khoản Admin tối cao!");
                return "redirect:/admin/users";
            }

            if ("USER".equals(user.getRole().getRoleName())) {
                com.anhthu.jewelry.model.Role adminRole = roleRepository.findByRoleName("ADMIN");
                if (adminRole == null) {
                    adminRole = new com.anhthu.jewelry.model.Role();
                    adminRole.setRoleName("ADMIN");
                    roleRepository.save(adminRole);
                }
                user.setRole(adminRole);
                redirectAttributes.addFlashAttribute("success", "🚀 Đã nâng cấp tài khoản '" + user.getFullName() + "' lên ADMIN!");
            } else {
                com.anhthu.jewelry.model.Role userRole = roleRepository.findByRoleName("USER");
                user.setRole(userRole);
                redirectAttributes.addFlashAttribute("success", "✅ Đã hạ quyền tài khoản '" + user.getFullName() + "' xuống USER.");
            }
            userRepository.save(user);
        }
        return "redirect:/admin/users";
    }

    // ==========================================
    // QUẢN LÝ MÃ GIẢM GIÁ (COUPON)
    // ==========================================
    @GetMapping("/coupons")
    public String listCoupons(Model model) {
        model.addAttribute("coupons", couponRepository.findAll());
        return "admin/coupons";
    }

    @PostMapping("/coupons/add")
    public String addCoupon(@RequestParam("code") String code,
                            @RequestParam("discountAmount") Double discountAmount,
                            @RequestParam("minOrderAmount") Double minOrderAmount,
                            @RequestParam("usageLimit") Integer usageLimit,
                            RedirectAttributes redirectAttributes) {
        try {
            Coupon existing = couponRepository.findByCode(code.toUpperCase());
            if (existing != null) {
                redirectAttributes.addFlashAttribute("error", "❌ Mã giảm giá này đã tồn tại!");
                return "redirect:/admin/coupons";
            }

            Coupon coupon = new Coupon();
            coupon.setCode(code.toUpperCase()); // Luôn lưu chữ IN HOA
            coupon.setDiscountAmount(discountAmount);
            coupon.setMinOrderAmount(minOrderAmount);
            coupon.setUsageLimit(usageLimit);
            coupon.setActive(true);
            couponRepository.save(coupon);
            redirectAttributes.addFlashAttribute("success", "✅ Đã tạo mã giảm giá '" + code.toUpperCase() + "' thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi khi thêm mã giảm giá!");
        }
        return "redirect:/admin/coupons";
    }

    @GetMapping("/coupons/toggle/{id}")
    public String toggleCouponStatus(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        Coupon coupon = couponRepository.findById(id).orElse(null);
        if (coupon != null) {
            coupon.setActive(!coupon.isActive()); // Đảo ngược trạng thái
            couponRepository.save(coupon);
            redirectAttributes.addFlashAttribute("success", "✅ Đã thay đổi trạng thái mã '" + coupon.getCode() + "'.");
        }
        return "redirect:/admin/coupons";
    }

    // ==========================================
    // QUẢN LÝ ĐÁNH GIÁ
    // ==========================================
    @GetMapping("/reviews")
    public String listReviews(Model model) {
        model.addAttribute("reviews", reviewService.getAllReviews());
        return "admin/reviews";
    }

    @GetMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.deleteReview(id);
            redirectAttributes.addFlashAttribute("success", "✅ Đã xóa đánh giá thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi khi xóa đánh giá: " + e.getMessage());
        }
        return "redirect:/admin/reviews";
    }
}
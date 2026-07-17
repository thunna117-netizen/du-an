package com.anhthu.jewelry.controller;

import com.anhthu.jewelry.model.Product;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.CategoryRepository;
import com.anhthu.jewelry.repository.ProductRepository;
import com.anhthu.jewelry.repository.UserRepository;
import com.anhthu.jewelry.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String homePage(Model model) {
        List<Product> featuredProducts = productRepository.findTop4ByOrderByProductIdDesc();
        model.addAttribute("products", featuredProducts);
        return "index";
    }


    @GetMapping("/product/{id}")
    public String productDetailPage(@PathVariable("id") Integer id, Model model, Authentication authentication) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return "redirect:/";
        }
        model.addAttribute("product", product);
        
        model.addAttribute("reviews", reviewService.getReviewsByProduct(id));

        boolean canReview = false;
        if (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser")) {
            User user = userRepository.findByUsername(authentication.getName());
            if (user != null) {
                canReview = reviewService.canUserReview(user, id);
            }
        }
        model.addAttribute("canReview", canReview);

        return "product-detail";
    }

    // ================= KHU VỰC CỬA HÀNG ================= //

    @GetMapping("/shop")
    public String shopPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String sort,
            Model model) {

        // 1. CHUẨN HÓA DỮ LIỆU: Bọc lót an toàn tuyệt đối cho số và chuỗi
        String searchKeyword = (keyword == null || keyword.trim().isEmpty()) ? "" : keyword;
        // Nếu không nhập giá, tự động set từ 0 đến 999 triệu
        Double searchMinPrice = (minPrice == null) ? 0.0 : minPrice;
        Double searchMaxPrice = (maxPrice == null) ? 999999999.0 : maxPrice;
        String searchBrand = (brand == null || brand.trim().isEmpty()) ? null : brand;

        // 2. TRUYỀN DỮ LIỆU RA GIAO DIỆN
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("currentCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("brands", productRepository.findAllBrands());

        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("currentBrand", brand);

        // 3. XỬ LÝ LOGIC SẮP XẾP
        Sort sortOrder = Sort.by(Sort.Direction.DESC, "productId"); // Mặc định mới nhất
        if ("price_asc".equals(sort)) {
            sortOrder = Sort.by(Sort.Direction.ASC, "price");
        } else if ("price_desc".equals(sort)) {
            sortOrder = Sort.by(Sort.Direction.DESC, "price");
        } else if ("newest".equals(sort)) {
            sortOrder = Sort.by(Sort.Direction.DESC, "productId");
        }

        // 4. GỌI TRUY VẤN (Chỉ dùng 1 hàm duy nhất)
        List<Product> filteredProducts = productRepository.filterProducts(
                searchKeyword, searchMinPrice, searchMaxPrice, categoryId, searchBrand, sortOrder
        );

        model.addAttribute("products", filteredProducts);

        return "shop";
    }

    // 2. Click thẳng vào Danh mục ở Menu trái
    @GetMapping("/shop/category/{id}")
    public String shopByCategory(@PathVariable("id") Integer id,
                                 @RequestParam(value = "keyword", required = false) String keyword,
                                 Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("currentCategoryId", id);
        model.addAttribute("brands", productRepository.findAllBrands()); // Nhớ bơm Brands vào đây nữa

        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("products", productRepository.findByProductNameContainingIgnoreCaseAndCategory_CategoryId(keyword, id));
        } else {
            model.addAttribute("products", productRepository.findByCategory_CategoryId(id));
        }
        return "shop";
    }
}
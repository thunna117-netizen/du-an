package com.anhthu.jewelry.controller;

import com.anhthu.jewelry.model.Role;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.RoleRepository;
import com.anhthu.jewelry.repository.UserRepository;
import com.anhthu.jewelry.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Random;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    // --- PHẦN ĐĂNG NHẬP & ĐĂNG KÝ ---
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    // ĐÃ NÂNG CẤP: Thêm @Valid và BindingResult để bắt lỗi
    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("user") User user,
                                  BindingResult bindingResult,
                                  Model model) {

        // 1. Kiểm tra các lỗi định dạng cơ bản (Trống, sai form Email/SĐT/Password)
        if (bindingResult.hasErrors()) {
            return "auth/register"; // Trả về lại trang đăng ký kèm thông báo lỗi đỏ
        }

        // 2. Chốt chặn: Kiểm tra trùng Email trong Database
        User existingUserByEmail = userRepository.findByEmail(user.getEmail());
        if (existingUserByEmail != null) {
            bindingResult.rejectValue("email", "error.user", "❌ Email này đã được đăng ký bởi một tài khoản khác!");
        }

        // 3. Chốt chặn: Kiểm tra trùng Tên đăng nhập (Username)
        User existingUserByUsername = userRepository.findByUsername(user.getUsername());
        if (existingUserByUsername != null) {
            bindingResult.rejectValue("username", "error.user", "❌ Tên đăng nhập này đã có người sử dụng!");
        }

        // 4. Nếu phát hiện trùng lặp ở bước 2 hoặc 3, dừng lại ngay!
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        // 5. Dữ liệu đã sạch 100%, tiến hành lưu xuống Database
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role role = roleRepository.findByRoleName("USER");
        if (role == null) {
            role = new Role();
            role.setRoleName("USER");
            roleRepository.save(role);
        }
        user.setRole(role);
        userRepository.save(user);

        return "redirect:/login?success";
    }

    // --- PHẦN QUÊN MẬT KHẨU & GỬI OTP ---

    // 1. Hiển thị trang nhập Email
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    // 2. Xử lý khi khách bấm "Gửi mã OTP"
    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            model.addAttribute("error", "Không tìm thấy tài khoản nào với email này!");
            return "auth/forgot-password";
        }

        // Tạo ngẫu nhiên mã OTP 6 số
        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setOtpCode(otp);
        userRepository.save(user); // Lưu mã OTP tạm vào database

        // Gọi anh Bưu tá gửi mail đi
        emailService.sendOtpEmail(email, otp);

        // Chuyển sang trang nhập mã OTP (mang theo email trên đường dẫn)
        return "redirect:/verify-otp?email=" + email;
    }

    // 3. Hiển thị trang Nhập mã OTP và Đổi mật khẩu
    @GetMapping("/verify-otp")
    public String verifyOtpPage(@RequestParam("email") String email, Model model) {
        model.addAttribute("email", email);
        return "auth/verify-otp";
    }

    // 4. Xử lý khi khách bấm "Xác nhận và Đổi mật khẩu"
    @PostMapping("/verify-otp")
    public String processVerifyOtp(@RequestParam("email") String email,
                                   @RequestParam("otp") String otp,
                                   @RequestParam("newPassword") String newPassword,
                                   Model model) {
        User user = userRepository.findByEmail(email);

        // Kiểm tra xem OTP có khớp không
        if (user != null && otp.equals(user.getOtpCode())) {
            // Đổi mật khẩu mới (nhớ mã hóa)
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setOtpCode(null); // Xóa mã OTP đi cho an toàn
            userRepository.save(user);

            return "redirect:/login?resetSuccess";
        }

        model.addAttribute("error", "Mã OTP không chính xác!");
        model.addAttribute("email", email);
        return "auth/verify-otp";
    }
}
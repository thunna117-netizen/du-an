package com.anhthu.jewelry.config;

import com.anhthu.jewelry.model.Role;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.RoleRepository;
import com.anhthu.jewelry.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Tạo quyền ADMIN nếu chưa có trong Database
        Role adminRole = roleRepository.findByRoleName("ADMIN");
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setRoleName("ADMIN");
            roleRepository.save(adminRole);
        }

        // 2. Tạo tài khoản chủ shop mang tên "anhthu"
        if (userRepository.findByUsername("anhthu") == null) {
            User adminUser = new User();
            adminUser.setUsername("anhthu");
            adminUser.setPassword(passwordEncoder.encode("123456"));
            adminUser.setEmail("admin.anhthu@gmail.com");

            // THÊM DÒNG NÀY ĐỂ HẾT LỖI: Điền Họ và Tên cho Admin
            adminUser.setFullName("Nguyễn Ngọc Anh Thư");
            adminUser.setFullName("Nguyễn Ngọc Anh Thư");
            adminUser.setPhone("0912345678"); // Thêm số điện thoại của Admin
            adminUser.setAddress("Thành phố Hồ Chí Minh"); // Thêm địa chỉ của Admin

            adminUser.setRole(adminRole);
            userRepository.save(adminUser);
            System.out.println("Đã khởi tạo tài khoản Admin: anhthu / 123456");
        }
    }
}
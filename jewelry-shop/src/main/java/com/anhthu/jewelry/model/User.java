package com.anhthu.jewelry.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "username", nullable = false, unique = true)
    private String username; // Tên đăng nhập

    @Column(name = "password", nullable = false)
    private String password; // Mật khẩu (sau này sẽ mã hóa)

    @Column(name = "full_name", nullable = false)
    private String fullName; // Họ tên người dùng

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    // Liên kết: Một người dùng sẽ thuộc 1 quyền (Ví dụ: Quyền Khách Hàng)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;

    // --- Constructor, Getters và Setters ---
    public User() {}

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    // Thêm trường này để lưu mã OTP lúc khách yêu cầu lấy lại mật khẩu
    @Column(name = "otp_code")
    private String otpCode;

    // --- Thêm Getter và Setter cho otpCode ở cuối file ---
    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
    private String phone;
    private String address;
    // Getter & Setter cho phone
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Getter & Setter cho address
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
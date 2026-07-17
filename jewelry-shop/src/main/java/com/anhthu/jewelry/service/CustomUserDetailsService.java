package com.anhthu.jewelry.service;

import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Tìm user trong database của bạn
        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new UsernameNotFoundException("Tài khoản không tồn tại!");
        }

        // Ép kiểu quyền hạn thêm chữ ROLE_ ở trước (quy định bắt buộc của Spring Security)
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().getRoleName());

        // Giao lại thông tin cho Spring Security tự động so sánh mật khẩu
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(authority)
        );
    }
}
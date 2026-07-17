package com.anhthu.jewelry.security;

import com.anhthu.jewelry.model.Role;
import com.anhthu.jewelry.model.User;
import com.anhthu.jewelry.repository.RoleRepository;
import com.anhthu.jewelry.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        if (authentication.getPrincipal() instanceof OAuth2User) {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String email = oAuth2User.getAttribute("email");
            String name = oAuth2User.getAttribute("name");
            
            if (email != null) {
                User user = userRepository.findByEmail(email);
                if (user == null) {
                    // Register new user
                    user = new User();
                    user.setEmail(email);
                    // Generate a safe username from email
                    user.setUsername(email.split("@")[0] + "_" + UUID.randomUUID().toString().substring(0, 5));
                    user.setFullName(name != null ? name : "Google User");
                    
                    // Generate a random password
                    String randomPassword = UUID.randomUUID().toString();
                    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                    user.setPassword(encoder.encode(randomPassword));
                    
                    Role userRole = roleRepository.findByRoleName("CUSTOMER");
                    user.setRole(userRole);
                    
                    userRepository.save(user);
                }
            }
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN")
                        || auth.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/");
        }
    }
}

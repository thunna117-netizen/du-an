package com.anhthu.jewelry.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lấy đường dẫn tuyệt đối tới thư mục chứa ảnh trên máy của Boss
        Path uploadDir = Paths.get("src/main/resources/static/images");
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        // Mở cửa cho phép web đọc thẳng file từ thư mục gốc này ngay lập tức
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:/" + uploadPath + "/");
    }
}
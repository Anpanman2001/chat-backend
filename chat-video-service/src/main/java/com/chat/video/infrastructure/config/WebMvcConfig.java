package com.chat.video.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String videos = Path.of(uploadDir, "videos").toAbsolutePath().toUri().toString();
        String covers = Path.of(uploadDir, "videos", "generated-covers").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/videos/covers/**").addResourceLocations("classpath:/static/videos/covers/");
        registry.addResourceHandler("/videos/generated-covers/**").addResourceLocations(covers);
        registry.addResourceHandler("/videos/**").addResourceLocations(videos);
    }
}

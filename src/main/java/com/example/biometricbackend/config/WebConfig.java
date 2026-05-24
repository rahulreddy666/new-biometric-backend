package com.example.biometricbackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // CORS is handled centrally in SecurityConfig.
    // Add MVC customizations here if needed (e.g. formatters, interceptors).
}
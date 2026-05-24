package com.example.biometricbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BiometricBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BiometricBackendApplication.class, args);
    }
}

package com.example.socialapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.socialapp.service.UserService;

@SpringBootApplication
public class SocialAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(SocialAppApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UserService userService) {
        return args -> {
            userService.createAdminIfNotExists("admin", "ChangeMe123!", "System Admin");
        };
    }
}



//kam'l can
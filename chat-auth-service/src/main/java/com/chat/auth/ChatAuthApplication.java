package com.chat.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.chat")
public class ChatAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatAuthApplication.class, args);
    }
}

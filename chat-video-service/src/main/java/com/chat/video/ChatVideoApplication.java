package com.chat.video;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.chat")
public class ChatVideoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatVideoApplication.class, args);
    }
}

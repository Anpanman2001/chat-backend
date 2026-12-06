package com.chat.game;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.chat")
@EnableFeignClients(basePackages = "com.chat.api.feign")
public class ChatGameApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatGameApplication.class, args);
    }
}

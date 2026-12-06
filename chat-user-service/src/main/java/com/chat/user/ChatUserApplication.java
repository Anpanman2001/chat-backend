package com.chat.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.chat")
@EnableFeignClients(basePackages = "com.chat.api.feign")
public class ChatUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatUserApplication.class, args);
    }
}

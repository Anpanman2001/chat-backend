package com.chat.message;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.chat")
@EnableFeignClients(basePackages = "com.chat.api.feign")
public class ChatMessageApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatMessageApplication.class, args);
    }
}

package com.chat.message.domain.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    private Long id;
    private String text;
    private String imageUrl;
    private String userId;
    private String userName;
    private String senderNickname;
    private String senderAvatar;
    private LocalDateTime createdAt;
}

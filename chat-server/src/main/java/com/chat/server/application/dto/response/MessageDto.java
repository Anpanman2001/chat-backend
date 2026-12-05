package com.chat.server.application.dto.response;

import com.chat.server.domain.message.Message;

import java.time.LocalDateTime;

public record MessageDto(Long id, String text, String imageUrl, String userId, String userName,
                         String senderNickname, String senderAvatar, LocalDateTime createdAt) {

    public static MessageDto from(Message message) {
        return new MessageDto(
                message.getId(),
                message.getText(),
                message.getImageUrl(),
                message.getUserId(),
                message.getUserName(),
                message.getSenderNickname(),
                message.getSenderAvatar(),
                message.getCreatedAt());
    }
}

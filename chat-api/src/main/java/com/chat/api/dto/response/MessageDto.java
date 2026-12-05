package com.chat.api.dto.response;

import java.time.LocalDateTime;

public record MessageDto(Long id, String text, String imageUrl, String userId, String userName,
                         String senderNickname, String senderAvatar, LocalDateTime createdAt) {
}

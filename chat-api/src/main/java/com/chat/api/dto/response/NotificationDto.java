package com.chat.api.dto.response;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        String title,
        String body,
        LocalDateTime createdAt,
        boolean read
) {
}

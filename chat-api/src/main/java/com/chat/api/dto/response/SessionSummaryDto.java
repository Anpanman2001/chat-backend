package com.chat.api.dto.response;

import java.time.LocalDateTime;

public record SessionSummaryDto(
        Long userId,
        String username,
        String lastMessage,
        LocalDateTime lastAt,
        int unread
) {
}

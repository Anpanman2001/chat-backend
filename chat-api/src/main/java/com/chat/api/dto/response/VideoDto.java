package com.chat.api.dto.response;

import java.time.LocalDateTime;

public record VideoDto(
        Long id,
        String title,
        String category,
        String coverUrl,
        String videoUrl,
        String author,
        String authorAvatar,
        int durationSeconds,
        long playCount,
        long danmakuCount,
        LocalDateTime createdAt
) {
}

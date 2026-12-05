package com.chat.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ScoreRequest(
        @NotNull(message = "分数不能为空")
        @PositiveOrZero(message = "分数不合法")
        Integer score) {
}

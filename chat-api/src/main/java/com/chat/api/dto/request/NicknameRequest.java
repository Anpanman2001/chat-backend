package com.chat.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NicknameRequest(
        @NotBlank(message = "昵称不能为空")
        @Size(min = 2, max = 20, message = "昵称长度需在 2-20 个字符之间")
        String nickname) {
}

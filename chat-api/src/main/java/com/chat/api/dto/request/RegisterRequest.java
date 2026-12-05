package com.chat.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 2, max = 32, message = "用户名长度需在 2-32 个字符之间")
        String username,
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, message = "密码长度至少 6 位")
        String password) {
}

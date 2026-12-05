package com.chat.api.dto.response;

public record AuthResponse(String token, UserInfo user) {
}

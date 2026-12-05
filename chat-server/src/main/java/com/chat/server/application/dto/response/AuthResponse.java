package com.chat.server.application.dto.response;

public record AuthResponse(String token, UserInfo user) {
}

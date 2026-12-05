package com.chat.server.application.dto.response;

public record LeaderboardEntry(int rank, String userId, String nickname, int score) {
}

package com.chat.api.dto.response;

public record LeaderboardEntry(int rank, String userId, String nickname, int score) {
}

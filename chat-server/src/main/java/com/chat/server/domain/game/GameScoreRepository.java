package com.chat.server.domain.game;

import java.util.List;

public interface GameScoreRepository {

    GameScore save(GameScore gameScore);

    List<ScoreRank> findTop10();

    Integer findMaxScoreByUserId(Long userId);

    long countUsersWithScoreGreaterThan(Integer score);

    interface ScoreRank {
        Long getUserId();

        String getNickname();

        Integer getScore();
    }
}

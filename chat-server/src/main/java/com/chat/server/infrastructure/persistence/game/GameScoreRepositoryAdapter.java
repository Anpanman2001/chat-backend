package com.chat.server.infrastructure.persistence.game;

import com.chat.server.domain.game.GameScore;
import com.chat.server.domain.game.GameScoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class GameScoreRepositoryAdapter implements GameScoreRepository {

    private final GameScoreJpaRepository jpaRepository;

    @Override
    public GameScore save(GameScore gameScore) {
        GameScoreEntity entity = GameScoreEntity.builder()
                .userId(gameScore.getUserId())
                .nickname(gameScore.getNickname())
                .score(gameScore.getScore())
                .createdAt(gameScore.getCreatedAt() == null ? LocalDateTime.now() : gameScore.getCreatedAt())
                .build();
        GameScoreEntity saved = jpaRepository.save(entity);
        return GameScore.builder()
                .id(saved.getId())
                .userId(saved.getUserId())
                .nickname(saved.getNickname())
                .score(saved.getScore())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Override
    public List<ScoreRank> findTop10() {
        return jpaRepository.findTop10();
    }

    @Override
    public Integer findMaxScoreByUserId(Long userId) {
        return jpaRepository.findMaxScoreByUserId(userId);
    }

    @Override
    public long countUsersWithScoreGreaterThan(Integer score) {
        return jpaRepository.countUsersWithScoreGreaterThan(score);
    }
}

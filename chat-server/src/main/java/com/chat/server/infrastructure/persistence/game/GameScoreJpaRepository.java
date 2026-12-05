package com.chat.server.infrastructure.persistence.game;

import com.chat.server.domain.game.GameScoreRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameScoreJpaRepository extends JpaRepository<GameScoreEntity, Long> {

    @Query("select g.userId as userId, g.nickname as nickname, max(g.score) as score " +
            "from GameScoreEntity g group by g.userId, g.nickname order by max(g.score) desc")
    List<GameScoreRepository.ScoreRank> findTop10(Pageable pageable);

    default List<GameScoreRepository.ScoreRank> findTop10() {
        return findTop10(PageRequest.of(0, 10));
    }

    @Query("select max(g.score) from GameScoreEntity g where g.userId = :userId")
    Integer findMaxScoreByUserId(@Param("userId") Long userId);

    @Query("select count(distinct g.userId) from GameScoreEntity g where g.score > :score")
    long countUsersWithScoreGreaterThan(@Param("score") Integer score);
}

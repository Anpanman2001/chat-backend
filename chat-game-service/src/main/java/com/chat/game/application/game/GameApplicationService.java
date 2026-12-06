package com.chat.game.application.game;

import com.chat.common.exception.BusinessException;
import com.chat.api.dto.request.ScoreRequest;
import com.chat.api.dto.response.GameStatsDto;
import com.chat.api.dto.response.LeaderboardEntry;
import com.chat.api.dto.response.MyRankResponse;
import com.chat.api.dto.response.ScoreSubmitResponse;
import com.chat.api.dto.response.UserInfo;
import com.chat.api.feign.UserFeignClient;
import com.chat.game.domain.game.GameScore;
import com.chat.game.domain.game.GameScoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameApplicationService {

    private final GameScoreRepository gameScoreRepository;
    private final UserFeignClient userFeignClient;

    public ScoreSubmitResponse submitScore(Long userId, String username, ScoreRequest request) {
        Integer score = request.score();
        if (score == null || score < 0) {
            throw BusinessException.badRequest("分数不合法");
        }

        String nickname = username;
        try {
            UserInfo user = userFeignClient.getById(userId);
            if (user != null && user.nickname() != null) {
                nickname = user.nickname();
            }
        } catch (Exception ignored) {
            // Feign 不可用时回退到 JWT 用户名，保证分数提交不被阻塞
        }

        GameScore saved = gameScoreRepository.save(GameScore.builder()
                .userId(userId)
                .nickname(nickname)
                .score(score)
                .build());
        return new ScoreSubmitResponse(saved.getId(), saved.getScore());
    }

    public List<LeaderboardEntry> getLeaderboard() {
        List<GameScoreRepository.ScoreRank> rows = gameScoreRepository.findTop10();
        LeaderboardEntry[] result = new LeaderboardEntry[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            GameScoreRepository.ScoreRank row = rows.get(i);
            result[i] = new LeaderboardEntry(
                    i + 1,
                    String.valueOf(row.getUserId()),
                    row.getNickname(),
                    row.getScore());
        }
        return List.of(result);
    }

    public MyRankResponse getMyRank(Long userId) {
        Integer maxScore = gameScoreRepository.findMaxScoreByUserId(userId);
        int score = maxScore == null ? 0 : maxScore;
        long better = gameScoreRepository.countUsersWithScoreGreaterThan(maxScore == null ? 0 : maxScore);
        return new MyRankResponse((int) better + 1, score);
    }

    public GameStatsDto getStats(Long userId) {
        MyRankResponse rank = getMyRank(userId);
        return new GameStatsDto(rank.score(), rank.rank());
    }
}

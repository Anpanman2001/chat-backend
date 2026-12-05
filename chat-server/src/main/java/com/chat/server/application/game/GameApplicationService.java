package com.chat.server.application.game;

import com.chat.common.exception.BusinessException;
import com.chat.server.application.dto.request.ScoreRequest;
import com.chat.server.application.dto.response.LeaderboardEntry;
import com.chat.server.application.dto.response.MyRankResponse;
import com.chat.server.application.dto.response.ScoreSubmitResponse;
import com.chat.server.domain.game.GameScore;
import com.chat.server.domain.game.GameScoreRepository;
import com.chat.server.domain.user.User;
import com.chat.server.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameApplicationService {

    private final GameScoreRepository gameScoreRepository;
    private final UserRepository userRepository;

    public ScoreSubmitResponse submitScore(Long userId, String username, ScoreRequest request) {
        Integer score = request.score();
        if (score == null || score < 0) {
            throw BusinessException.badRequest("分数不合法");
        }

        String nickname = userRepository.findById(userId)
                .map(User::getNickname)
                .orElse(username);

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
}

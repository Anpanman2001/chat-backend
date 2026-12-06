package com.chat.game.interfaces.facade.game;

import com.chat.api.dto.request.ScoreRequest;
import com.chat.api.dto.response.GameStatsDto;
import com.chat.api.dto.response.LeaderboardEntry;
import com.chat.api.dto.response.MyRankResponse;
import com.chat.api.dto.response.ScoreSubmitResponse;
import com.chat.game.application.game.GameApplicationService;
import com.chat.game.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "游戏")
@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameApi {

    private final GameApplicationService gameApplicationService;

    @PostMapping("/score")
    @ResponseStatus(HttpStatus.CREATED)
    public ScoreSubmitResponse submitScore(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                           @Validated @RequestBody ScoreRequest request) {
        return gameApplicationService.submitScore(currentUser.id(), currentUser.username(), request);
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> getLeaderboard() {
        return gameApplicationService.getLeaderboard();
    }

    @GetMapping("/my-rank")
    public MyRankResponse getMyRank(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return gameApplicationService.getMyRank(currentUser.id());
    }

    @GetMapping("/stats")
    public GameStatsDto getStats(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return gameApplicationService.getStats(currentUser.id());
    }
}

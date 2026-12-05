package com.chat.server.interfaces.game;

import com.chat.server.application.dto.request.ScoreRequest;
import com.chat.server.application.dto.response.LeaderboardEntry;
import com.chat.server.application.dto.response.MyRankResponse;
import com.chat.server.application.dto.response.ScoreSubmitResponse;
import com.chat.server.application.game.GameApplicationService;
import com.chat.server.infrastructure.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {

    private final GameApplicationService gameApplicationService;

    @PostMapping("/score")
    @ResponseStatus(HttpStatus.CREATED)
    public ScoreSubmitResponse submitScore(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                           @RequestBody ScoreRequest request) {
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
}

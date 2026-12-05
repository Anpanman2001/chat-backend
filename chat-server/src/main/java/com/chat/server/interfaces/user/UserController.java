package com.chat.server.interfaces.user;

import com.chat.server.application.dto.request.AvatarRequest;
import com.chat.server.application.dto.request.NicknameRequest;
import com.chat.server.application.dto.response.AvatarResponse;
import com.chat.server.application.dto.response.UserInfo;
import com.chat.server.application.user.UserApplicationService;
import com.chat.server.infrastructure.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserApplicationService userApplicationService;

    @GetMapping("/profile")
    public UserInfo getProfile(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return userApplicationService.getProfile(currentUser.id());
    }

    @PutMapping("/nickname")
    public Map<String, String> updateNickname(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                              @RequestBody NicknameRequest request) {
        return Map.of("nickname", userApplicationService.updateNickname(currentUser.id(), request));
    }

    @PutMapping("/avatar")
    public AvatarResponse updateAvatar(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                       @RequestBody AvatarRequest request) {
        return new AvatarResponse(userApplicationService.updateAvatar(currentUser.id(), request));
    }
}

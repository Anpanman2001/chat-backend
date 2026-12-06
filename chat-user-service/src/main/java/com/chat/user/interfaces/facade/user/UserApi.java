package com.chat.user.interfaces.facade.user;

import com.chat.api.dto.request.AvatarRequest;
import com.chat.api.dto.request.NicknameRequest;
import com.chat.api.dto.response.AvatarResponse;
import com.chat.api.dto.response.NotificationDto;
import com.chat.api.dto.response.UserInfo;
import com.chat.user.application.user.UserApplicationService;
import com.chat.user.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "用户")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserApi {

    private final UserApplicationService userApplicationService;

    @GetMapping("/profile")
    public UserInfo getProfile(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return userApplicationService.getProfile(currentUser.id());
    }

    @PutMapping("/nickname")
    public Map<String, String> updateNickname(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                              @Validated @RequestBody NicknameRequest request) {
        return Map.of("nickname", userApplicationService.updateNickname(currentUser.id(), request));
    }

    @PutMapping("/avatar")
    public AvatarResponse updateAvatar(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                       @Validated @RequestBody AvatarRequest request) {
        return userApplicationService.updateAvatar(currentUser.id(), request);
    }

    @GetMapping("/notifications")
    public List<NotificationDto> getNotifications() {
        return List.of();
    }
}

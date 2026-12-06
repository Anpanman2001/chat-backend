package com.chat.auth.interfaces.internal;

import com.chat.api.dto.request.AvatarRequest;
import com.chat.api.dto.request.NicknameRequest;
import com.chat.api.dto.response.AvatarResponse;
import com.chat.api.dto.response.UserInfo;
import com.chat.auth.application.user.UserApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内部用户资料 API：供 user / message / game 服务通过 Feign 调用。
 * 不对外暴露（网关仅在本服务集群内路由）。
 */
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserApi {

    private final UserApplicationService userApplicationService;

    @GetMapping("/{userId}")
    public UserInfo getById(@PathVariable("userId") Long userId) {
        return userApplicationService.getProfile(userId);
    }

    @GetMapping("/by-username/{username}")
    public UserInfo getByUsername(@PathVariable("username") String username) {
        return userApplicationService.getProfileByUsername(username);
    }

    @GetMapping("/ids")
    public List<Long> getAllUserIds() {
        return userApplicationService.getAllUserIds();
    }

    @PutMapping("/{userId}/nickname")
    public String updateNickname(@PathVariable("userId") Long userId,
                                 @RequestBody NicknameRequest request) {
        return userApplicationService.updateNickname(userId, request);
    }

    @PutMapping("/{userId}/avatar")
    public AvatarResponse updateAvatar(@PathVariable("userId") Long userId,
                                       @RequestBody AvatarRequest request) {
        return new AvatarResponse(userApplicationService.updateAvatar(userId, request));
    }
}

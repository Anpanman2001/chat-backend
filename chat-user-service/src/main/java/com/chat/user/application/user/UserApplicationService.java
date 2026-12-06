package com.chat.user.application.user;

import com.chat.api.dto.request.AvatarRequest;
import com.chat.api.dto.request.NicknameRequest;
import com.chat.api.dto.response.AvatarResponse;
import com.chat.api.dto.response.UserInfo;
import com.chat.api.feign.UserFeignClient;
import com.chat.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户服务不再直接访问 users 表，改为通过 Feign 调用认证服务的内部 API。
 */
@Service
@RequiredArgsConstructor
public class UserApplicationService {

    private final UserFeignClient userFeignClient;

    public UserInfo getProfile(Long userId) {
        return userFeignClient.getById(userId);
    }

    public String updateNickname(Long userId, NicknameRequest request) {
        String nickname = request.nickname();
        if (nickname == null || nickname.isBlank()) {
            throw BusinessException.badRequest("昵称不能为空");
        }
        String trimmed = nickname.trim();
        if (trimmed.length() < 2 || trimmed.length() > 20) {
            throw BusinessException.badRequest("昵称长度需在 2-20 个字符之间");
        }
        return userFeignClient.updateNickname(userId, new NicknameRequest(trimmed));
    }

    public AvatarResponse updateAvatar(Long userId, AvatarRequest request) {
        return userFeignClient.updateAvatar(userId, request);
    }
}

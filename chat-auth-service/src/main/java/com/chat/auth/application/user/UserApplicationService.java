package com.chat.auth.application.user;

import com.chat.common.exception.BusinessException;
import com.chat.api.dto.request.AvatarRequest;
import com.chat.api.dto.request.NicknameRequest;
import com.chat.api.dto.response.UserInfo;
import com.chat.auth.domain.user.User;
import com.chat.auth.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserApplicationService {

    private final UserRepository userRepository;

    public UserInfo getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        return new UserInfo(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl());
    }

    public UserInfo getProfileByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        return new UserInfo(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl());
    }

    public List<Long> getAllUserIds() {
        return userRepository.findAllIds();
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
        userRepository.updateNickname(userId, trimmed);
        return trimmed;
    }

    public String updateAvatar(Long userId, AvatarRequest request) {
        String value = request.avatarUrl() == null ? null : request.avatarUrl().trim();
        if (value == null || value.isEmpty()) {
            value = null;
        }
        userRepository.updateAvatar(userId, value);
        return value;
    }
}

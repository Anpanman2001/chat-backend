package com.chat.server.application.auth;

import com.chat.common.exception.BusinessException;
import com.chat.common.security.JwtTokenProvider;
import com.chat.server.application.dto.request.LoginRequest;
import com.chat.server.application.dto.request.RegisterRequest;
import com.chat.server.application.dto.response.AuthResponse;
import com.chat.server.application.dto.response.UserInfo;
import com.chat.server.domain.user.User;
import com.chat.server.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthResponse register(RegisterRequest request) {
        String username = request.username();
        String password = request.password();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw BusinessException.badRequest("用户名和密码不能为空");
        }
        if (username.length() < 2 || username.length() > 32) {
            throw BusinessException.badRequest("用户名长度需在 2-32 个字符之间");
        }
        if (password.length() < 6) {
            throw BusinessException.badRequest("密码长度至少 6 位");
        }
        if (userRepository.existsByUsername(username)) {
            throw BusinessException.conflict("该用户名已被注册");
        }

        String nickname = "用户" + ThreadLocalRandom.current().nextInt(1000, 10000);
        User user = userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .nickname(nickname)
                .createdAt(LocalDateTime.now())
                .build());

        return new AuthResponse(
                jwtTokenProvider.generateToken(user.getId(), user.getUsername()),
                toUserInfo(user));
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.username();
        String password = request.password();
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw BusinessException.badRequest("用户名和密码不能为空");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.unauthorized("用户名或密码错误"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }

        return new AuthResponse(
                jwtTokenProvider.generateToken(user.getId(), user.getUsername()),
                toUserInfo(user));
    }

    private UserInfo toUserInfo(User user) {
        return new UserInfo(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl());
    }
}

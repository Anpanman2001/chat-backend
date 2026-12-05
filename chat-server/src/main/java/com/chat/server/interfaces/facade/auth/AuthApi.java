package com.chat.server.interfaces.facade.auth;

import com.chat.server.application.auth.AuthApplicationService;
import com.chat.api.dto.request.LoginRequest;
import com.chat.api.dto.request.RegisterRequest;
import com.chat.api.dto.response.AuthResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthApi {

    private final AuthApplicationService authApplicationService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Validated @RequestBody RegisterRequest request) {
        return authApplicationService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Validated @RequestBody LoginRequest request) {
        return authApplicationService.login(request);
    }
}

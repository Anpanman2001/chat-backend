package com.chat.api.feign;

import com.chat.api.dto.request.AvatarRequest;
import com.chat.api.dto.request.NicknameRequest;
import com.chat.api.dto.response.AvatarResponse;
import com.chat.api.dto.response.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 用户资料服务契约：供 message / game / user 服务跨域查询用户昵称与头像。
 * 真实实现位于 chat-auth-service 的 InternalUserApi。
 */
@FeignClient(
        name = "${chat.service.auth.name:chat-auth-service}",
        url = "${chat.service.auth.url:http://localhost:3001}",
        path = "/internal/users"
)
public interface UserFeignClient {

    @GetMapping("/{userId}")
    UserInfo getById(@PathVariable("userId") Long userId);

    @GetMapping("/by-username/{username}")
    UserInfo getByUsername(@PathVariable("username") String username);

    @GetMapping("/ids")
    List<Long> getAllUserIds();

    @PutMapping("/{userId}/nickname")
    String updateNickname(@PathVariable("userId") Long userId,
                          @RequestBody NicknameRequest request);

    @PutMapping("/{userId}/avatar")
    AvatarResponse updateAvatar(@PathVariable("userId") Long userId,
                                @RequestBody AvatarRequest request);
}

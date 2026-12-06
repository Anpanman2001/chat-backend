package com.chat.message.application.message;

import com.chat.api.dto.request.SendMessageRequest;
import com.chat.api.dto.response.MessageDto;
import com.chat.api.dto.response.UserInfo;
import com.chat.api.feign.UserFeignClient;
import com.chat.common.exception.BusinessException;
import com.chat.message.domain.message.Message;
import com.chat.message.domain.message.MessageEventPublisher;
import com.chat.message.domain.message.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageApplicationService {

    private final MessageRepository messageRepository;
    private final MessageEventPublisher eventPublisher;
    private final UserFeignClient userFeignClient;

    public List<MessageDto> getRecentMessages() {
        return messageRepository.findRecent(100).stream().map(MessageAssembler::toDto).toList();
    }

    public MessageDto sendMessage(Long currentUserId, String currentUsername, SendMessageRequest request) {
        String text = request.text();
        String imageUrl = request.imageUrl();
        if ((text == null || text.isEmpty()) && (imageUrl == null || imageUrl.isEmpty())) {
            throw BusinessException.badRequest("消息内容不能为空");
        }

        String userId = String.valueOf(currentUserId);
        String userName = currentUsername;
        String nickname = userName;
        String avatar = null;
        try {
            UserInfo sender = userFeignClient.getById(currentUserId);
            if (sender != null && sender.nickname() != null) {
                nickname = sender.nickname();
            }
            if (sender != null) {
                avatar = sender.avatarUrl();
            }
        } catch (Exception ignored) {
            // Feign 不可用时回退到 JWT 中的用户名，保证消息发送不被阻塞
        }

        Message message = messageRepository.save(Message.builder()
                .text(text == null || text.isEmpty() ? null : text)
                .imageUrl(imageUrl == null || imageUrl.isEmpty() ? null : imageUrl)
                .userId(userId)
                .userName(userName)
                .senderNickname(nickname)
                .senderAvatar(avatar)
                .createdAt(LocalDateTime.now())
                .build());

        eventPublisher.publishNewMessage(message);
        return MessageAssembler.toDto(message);
    }
}

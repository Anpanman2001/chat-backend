package com.chat.message.application.message;

import com.chat.api.dto.request.SendMessageRequest;
import com.chat.api.dto.response.AiSummaryDto;
import com.chat.api.dto.response.MessageDto;
import com.chat.api.dto.response.SessionSummaryDto;
import com.chat.api.dto.response.UserInfo;
import com.chat.api.feign.UserFeignClient;
import com.chat.common.exception.BusinessException;
import com.chat.message.domain.message.ConversationUnreadRepository;
import com.chat.message.domain.message.Message;
import com.chat.message.domain.message.MessageEventPublisher;
import com.chat.message.domain.message.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageApplicationService {

    private final MessageRepository messageRepository;
    private final MessageEventPublisher eventPublisher;
    private final UserFeignClient userFeignClient;
    private final ConversationUnreadRepository unreadRepository;

    public List<MessageDto> getRecentMessages() {
        return messageRepository.findRecent(100).stream().map(MessageAssembler::toDto).toList();
    }

    public List<SessionSummaryDto> getSessions(Long currentUserId) {
        Map<Long, SessionSummaryDto> sessions = new LinkedHashMap<>();
        Map<Long, Integer> unread = unreadRepository.findUnreadByUser(currentUserId);
        for (Message message : messageRepository.findRecent(100)) {
            long userId;
            try {
                userId = Long.parseLong(message.getUserId());
            } catch (NumberFormatException ignored) {
                continue;
            }
            if (userId == currentUserId) continue;
            String nickname = message.getSenderNickname() != null
                    ? message.getSenderNickname()
                    : message.getUserName();
            String lastMessage = message.getText() != null
                    ? message.getText()
                    : (message.getImageUrl() != null ? "[图片]" : "");
            // findRecent 按时间升序，put 覆盖保证每个用户保留最新一条
            sessions.put(userId, new SessionSummaryDto(
                    userId,
                    nickname,
                    lastMessage,
                    message.getCreatedAt(),
                    unread.getOrDefault(userId, 0)));
        }
        return List.copyOf(sessions.values());
    }

    public void markSessionRead(Long currentUserId, Long senderId) {
        unreadRepository.markRead(currentUserId, senderId);
    }

    public AiSummaryDto getAiSummary() {
        List<Message> recent = messageRepository.findRecent(5);
        String summary = recent.stream()
                .map(message -> message.getUserName() + ": " +
                        (message.getText() != null ? message.getText() : "[图片]"))
                .collect(Collectors.joining("；"));
        return new AiSummaryDto(summary.isEmpty() ? "暂无消息" : summary, recent.size());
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

        try {
            List<Long> recipientIds = userFeignClient.getAllUserIds().stream()
                    .filter(id -> !id.equals(currentUserId))
                    .toList();
            unreadRepository.incrementForRecipients(currentUserId, recipientIds);
        } catch (Exception ignored) {
            // 用户列表不可用时不影响消息发送，仅跳过未读计数
        }

        eventPublisher.publishNewMessage(message);
        return MessageAssembler.toDto(message);
    }
}

package com.chat.server.application.message;

import com.chat.common.exception.BusinessException;
import com.chat.server.application.dto.request.SendMessageRequest;
import com.chat.server.application.dto.response.MessageDto;
import com.chat.server.domain.message.Message;
import com.chat.server.domain.message.MessageEventPublisher;
import com.chat.server.domain.message.MessageRepository;
import com.chat.server.domain.user.User;
import com.chat.server.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageApplicationService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final MessageEventPublisher eventPublisher;

    public List<MessageDto> getRecentMessages() {
        return messageRepository.findRecent(100).stream().map(MessageDto::from).toList();
    }

    public MessageDto sendMessage(Long currentUserId, String currentUsername, SendMessageRequest request) {
        String text = request.text();
        String imageUrl = request.imageUrl();
        if ((text == null || text.isEmpty()) && (imageUrl == null || imageUrl.isEmpty())) {
            throw BusinessException.badRequest("消息内容不能为空");
        }

        String userId = String.valueOf(currentUserId);
        String userName = currentUsername;
        User sender = userRepository.findById(currentUserId).orElse(null);

        Message message = messageRepository.save(Message.builder()
                .text(text == null || text.isEmpty() ? null : text)
                .imageUrl(imageUrl == null || imageUrl.isEmpty() ? null : imageUrl)
                .userId(userId)
                .userName(userName)
                .senderNickname(sender == null ? userName : sender.getNickname())
                .senderAvatar(sender == null ? null : sender.getAvatarUrl())
                .createdAt(LocalDateTime.now())
                .build());

        eventPublisher.publishNewMessage(message);
        return MessageDto.from(message);
    }
}

package com.chat.message.infrastructure.persistence.message;

import com.chat.message.domain.message.Message;
import com.chat.message.domain.message.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class MessageRepositoryAdapter implements MessageRepository {

    private final MessageJpaRepository jpaRepository;

    @Override
    public List<Message> findRecent(int limit) {
        return jpaRepository.findRecent(limit).stream().map(this::toDomain).toList();
    }

    @Override
    public Message save(Message message) {
        MessageEntity entity = MessageEntity.builder()
                .text(message.getText())
                .imageUrl(message.getImageUrl())
                .userId(message.getUserId())
                .userName(message.getUserName())
                .senderNickname(message.getSenderNickname())
                .senderAvatar(message.getSenderAvatar())
                .createdAt(message.getCreatedAt() == null ? LocalDateTime.now() : message.getCreatedAt())
                .build();
        return toDomain(jpaRepository.save(entity));
    }

    private Message toDomain(MessageEntity entity) {
        return Message.builder()
                .id(entity.getId())
                .text(entity.getText())
                .imageUrl(entity.getImageUrl())
                .userId(entity.getUserId())
                .userName(entity.getUserName())
                .senderNickname(entity.getSenderNickname())
                .senderAvatar(entity.getSenderAvatar())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}

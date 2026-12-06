package com.chat.message.infrastructure.persistence.unread;

import com.chat.message.domain.message.ConversationUnreadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class ConversationUnreadRepositoryAdapter implements ConversationUnreadRepository {

    private final ConversationUnreadJpaRepository jpaRepository;

    @Override
    public Map<Long, Integer> findUnreadByUser(Long userId) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        for (ConversationUnreadEntity entity : jpaRepository.findAllByIdUserId(userId)) {
            result.put(entity.getId().getSenderId(), entity.getUnreadCount());
        }
        return result;
    }

    @Override
    @Transactional
    public void incrementForRecipients(Long senderId, List<Long> recipientIds) {
        LocalDateTime now = LocalDateTime.now();
        for (Long recipientId : recipientIds) {
            ConversationUnreadId id = new ConversationUnreadId(recipientId, senderId);
            ConversationUnreadEntity entity = jpaRepository.findById(id)
                    .orElseGet(() -> ConversationUnreadEntity.builder()
                            .id(id)
                            .unreadCount(0)
                            .build());
            jpaRepository.save(ConversationUnreadEntity.builder()
                    .id(id)
                    .unreadCount(entity.getUnreadCount() + 1)
                    .updatedAt(now)
                    .build());
        }
    }

    @Override
    @Transactional
    public void markRead(Long userId, Long senderId) {
        ConversationUnreadId id = new ConversationUnreadId(userId, senderId);
        ConversationUnreadEntity entity = jpaRepository.findById(id).orElse(null);
        if (entity == null) return;
        jpaRepository.save(ConversationUnreadEntity.builder()
                .id(id)
                .unreadCount(0)
                .updatedAt(LocalDateTime.now())
                .build());
    }
}

package com.chat.message.infrastructure.persistence.unread;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationUnreadJpaRepository
        extends JpaRepository<ConversationUnreadEntity, ConversationUnreadId> {

    List<ConversationUnreadEntity> findAllByIdUserId(Long userId);
}

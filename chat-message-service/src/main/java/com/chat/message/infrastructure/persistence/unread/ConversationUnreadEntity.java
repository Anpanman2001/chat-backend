package com.chat.message.infrastructure.persistence.unread;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "conversation_unread")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationUnreadEntity {

    @EmbeddedId
    private ConversationUnreadId id;

    @Column(name = "unread_count", nullable = false)
    private int unreadCount;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

package com.chat.message.domain.message;

import java.util.List;
import java.util.Map;

public interface ConversationUnreadRepository {

    Map<Long, Integer> findUnreadByUser(Long userId);

    void incrementForRecipients(Long senderId, List<Long> recipientIds);

    void markRead(Long userId, Long senderId);
}

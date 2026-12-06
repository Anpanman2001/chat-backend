package com.chat.message.domain.message;

import java.util.List;

public interface MessageRepository {

    List<Message> findRecent(int limit);

    Message save(Message message);
}

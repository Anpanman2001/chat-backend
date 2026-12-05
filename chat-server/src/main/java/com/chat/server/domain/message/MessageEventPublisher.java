package com.chat.server.domain.message;

public interface MessageEventPublisher {

    void publishNewMessage(Message message);
}

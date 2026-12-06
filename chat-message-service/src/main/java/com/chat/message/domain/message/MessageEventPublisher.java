package com.chat.message.domain.message;

public interface MessageEventPublisher {

    void publishNewMessage(Message message);
}

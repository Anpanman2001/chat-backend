package com.chat.message.infrastructure.socketio;

import com.chat.message.domain.message.Message;
import com.chat.message.domain.message.MessageEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class MessageEventPublisherAdapter implements MessageEventPublisher {

    private final SocketIoSessionRegistry registry;

    @Override
    public void publishNewMessage(Message message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", message.getId());
        payload.put("text", message.getText());
        payload.put("image_url", message.getImageUrl());
        payload.put("user_id", message.getUserId());
        payload.put("user_name", message.getUserName());
        payload.put("sender_nickname", message.getSenderNickname());
        payload.put("sender_avatar", message.getSenderAvatar());
        payload.put("created_at", message.getCreatedAt() == null
                ? null
                : message.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        registry.broadcast("new_message", payload);
    }
}

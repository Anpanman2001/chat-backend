package com.chat.server.application.message;

import com.chat.api.dto.response.MessageDto;
import com.chat.server.domain.message.Message;

public final class MessageAssembler {

    private MessageAssembler() {
    }

    public static MessageDto toDto(Message message) {
        return new MessageDto(
                message.getId(),
                message.getText(),
                message.getImageUrl(),
                message.getUserId(),
                message.getUserName(),
                message.getSenderNickname(),
                message.getSenderAvatar(),
                message.getCreatedAt());
    }
}

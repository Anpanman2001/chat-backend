package com.chat.server.interfaces.message;

import com.chat.server.application.dto.request.SendMessageRequest;
import com.chat.server.application.dto.response.MessageDto;
import com.chat.server.application.message.MessageApplicationService;
import com.chat.server.infrastructure.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageApplicationService messageApplicationService;

    @GetMapping
    public List<MessageDto> getMessages() {
        return messageApplicationService.getRecentMessages();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto sendMessage(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                  @RequestBody SendMessageRequest request) {
        return messageApplicationService.sendMessage(currentUser.id(), currentUser.username(), request);
    }
}

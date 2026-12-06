package com.chat.message.interfaces.facade.message;

import com.chat.api.dto.request.SendMessageRequest;
import com.chat.api.dto.response.AiSummaryDto;
import com.chat.api.dto.response.MessageDto;
import com.chat.api.dto.response.SessionSummaryDto;
import com.chat.message.application.message.MessageApplicationService;
import com.chat.message.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "消息")
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageApi {

    private final MessageApplicationService messageApplicationService;

    @GetMapping
    public List<MessageDto> getMessages() {
        return messageApplicationService.getRecentMessages();
    }

    @GetMapping("/sessions")
    public List<SessionSummaryDto> getSessions(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return messageApplicationService.getSessions(currentUser.id());
    }

    @GetMapping("/ai-summary")
    public AiSummaryDto getAiSummary() {
        return messageApplicationService.getAiSummary();
    }

    @PostMapping("/sessions/{senderId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markSessionRead(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                @PathVariable("senderId") Long senderId) {
        messageApplicationService.markSessionRead(currentUser.id(), senderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto sendMessage(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                  @Validated @RequestBody SendMessageRequest request) {
        return messageApplicationService.sendMessage(currentUser.id(), currentUser.username(), request);
    }
}

package com.chat.game.interfaces.facade.welfare;

import com.chat.api.dto.response.WelfareTaskDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Tag(name = "福利任务")
@RestController
@RequestMapping("/api/welfare")
public class WelfareApi {

    private static final List<WelfareTaskDto> TASKS = List.of(
            new WelfareTaskDto("share_l60", "分享L60交付12万台海报", 10, false),
            new WelfareTaskDto("share_nov", "分享11月交付量海报", 10, false)
    );
    private static final Set<String> CLAIMED_IDS = ConcurrentHashMap.newKeySet();

    @GetMapping("/tasks")
    public List<WelfareTaskDto> getTasks() {
        return TASKS.stream()
                .map(task -> new WelfareTaskDto(
                        task.id(), task.title(), task.points(), CLAIMED_IDS.contains(task.id())))
                .toList();
    }

    @PostMapping("/tasks/{id}/claim")
    public WelfareTaskDto claim(@PathVariable String id) {
        final WelfareTaskDto task = TASKS.stream()
                .filter(candidate -> candidate.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "task not found"));
        CLAIMED_IDS.add(id);
        return new WelfareTaskDto(task.id(), task.title(), task.points(), true);
    }
}

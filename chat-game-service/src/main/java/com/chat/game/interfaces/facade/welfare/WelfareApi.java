package com.chat.game.interfaces.facade.welfare;

import com.chat.api.dto.response.WelfareTaskDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "福利任务")
@RestController
@RequestMapping("/api/welfare")
public class WelfareApi {

    @GetMapping("/tasks")
    public List<WelfareTaskDto> getTasks() {
        return List.of(
                new WelfareTaskDto("share_l60", "分享L60交付12万台海报", 10, false),
                new WelfareTaskDto("share_nov", "分享11月交付量海报", 10, false)
        );
    }
}

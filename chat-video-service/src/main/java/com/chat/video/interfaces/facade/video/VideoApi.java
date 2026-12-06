package com.chat.video.interfaces.facade.video;

import com.chat.api.dto.response.VideoDto;
import com.chat.video.application.video.VideoApplicationService;
import com.chat.video.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "视频")
@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoApi {

    private final VideoApplicationService videoApplicationService;

    @GetMapping("/feed")
    public List<VideoDto> getFeed(@RequestParam(required = false, defaultValue = "recommend") String category) {
        return videoApplicationService.getFeed(category);
    }

    @GetMapping("/{id}/play")
    public VideoDto play(@PathVariable("id") Long id) {
        return videoApplicationService.play(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VideoDto upload(@AuthenticationPrincipal AuthenticatedUser currentUser,
                           @RequestParam @NotBlank String title,
                           @RequestParam(required = false, defaultValue = "recommend") String category,
                           @RequestParam(required = false) String coverUrl,
                           @RequestParam("file") MultipartFile file,
                           @RequestParam(required = false) MultipartFile cover) {
        return videoApplicationService.upload(
                title,
                category,
                currentUser == null ? null : currentUser.username(),
                coverUrl,
                file,
                cover
        );
    }
}

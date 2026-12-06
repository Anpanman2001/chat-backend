package com.chat.video.domain.video;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Video {

    private Long id;
    private String title;
    private String category;
    private String coverUrl;
    private String videoUrl;
    private String author;
    private String authorAvatar;
    private int durationSeconds;
    private long playCount;
    private long danmakuCount;
    private LocalDateTime createdAt;
}

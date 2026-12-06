package com.chat.video.application.video;

import com.chat.api.dto.response.VideoDto;
import com.chat.video.domain.video.Video;
import com.chat.video.domain.video.VideoRepository;
import com.chat.video.infrastructure.storage.VideoCoverGenerator;
import com.chat.video.infrastructure.storage.VideoFileStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoApplicationService {

    private final VideoRepository videoRepository;
    private final VideoFileStorage fileStorage;
    private final VideoCoverGenerator coverGenerator;

    public List<VideoDto> getFeed(String category) {
        return videoRepository.findFeed(category, 50).stream()
                .map(this::toDto)
                .toList();
    }

    public VideoDto play(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "视频不存在"));
        videoRepository.incrementPlayCount(id);
        return toDto(Video.builder()
                .id(video.getId())
                .title(video.getTitle())
                .category(video.getCategory())
                .coverUrl(video.getCoverUrl())
                .videoUrl(video.getVideoUrl())
                .author(video.getAuthor())
                .authorAvatar(video.getAuthorAvatar())
                .durationSeconds(video.getDurationSeconds())
                .playCount(video.getPlayCount() + 1)
                .danmakuCount(video.getDanmakuCount())
                .createdAt(video.getCreatedAt())
                .build());
    }

    public VideoDto upload(String title, String category, String author, String coverUrl,
                           MultipartFile file, MultipartFile cover) {
        VideoFileStorage.StoredFile stored = fileStorage.save(file);
        String resolvedCover = coverUrl;
        if (cover != null && !cover.isEmpty()) {
            resolvedCover = fileStorage.saveCover(cover);
        }
        if (resolvedCover == null || resolvedCover.isBlank()) {
            resolvedCover = coverGenerator.generateFirstFrame(stored.path());
        }
        Video saved = videoRepository.save(Video.builder()
                .title(title)
                .category(category == null || category.isBlank() ? "recommend" : category)
                .coverUrl(resolvedCover)
                .videoUrl(stored.url())
                .author(author == null || author.isBlank() ? "匿名 UP" : author)
                .durationSeconds(0)
                .build());
        return toDto(saved);
    }

    private VideoDto toDto(Video video) {
        return new VideoDto(
                video.getId(),
                video.getTitle(),
                video.getCategory(),
                video.getCoverUrl(),
                video.getVideoUrl(),
                video.getAuthor(),
                video.getAuthorAvatar(),
                video.getDurationSeconds(),
                video.getPlayCount(),
                video.getDanmakuCount(),
                video.getCreatedAt()
        );
    }
}

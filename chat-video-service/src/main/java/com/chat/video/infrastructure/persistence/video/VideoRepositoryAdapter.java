package com.chat.video.infrastructure.persistence.video;

import com.chat.video.domain.video.Video;
import com.chat.video.domain.video.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class VideoRepositoryAdapter implements VideoRepository {

    private final VideoJpaRepository jpaRepository;

    @Override
    public List<Video> findFeed(String category, int limit) {
        List<VideoEntity> entities = (category == null || category.isBlank()
                || "recommend".equals(category))
                ? jpaRepository.findTop50ByOrderByCreatedAtDesc()
                : jpaRepository.findTop50ByCategoryOrderByCreatedAtDesc(category);
        return entities.stream().limit(limit).map(this::toDomain).toList();
    }

    @Override
    public Optional<Video> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Video save(Video video) {
        VideoEntity entity = VideoEntity.builder()
                .id(video.getId())
                .title(video.getTitle())
                .category(video.getCategory())
                .coverUrl(video.getCoverUrl())
                .videoUrl(video.getVideoUrl())
                .author(video.getAuthor())
                .authorAvatar(video.getAuthorAvatar())
                .durationSeconds(video.getDurationSeconds())
                .playCount((int) video.getPlayCount())
                .danmakuCount((int) video.getDanmakuCount())
                .createdAt(video.getCreatedAt())
                .build();
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional
    public void incrementPlayCount(Long id) {
        jpaRepository.incrementPlayCount(id);
    }

    private Video toDomain(VideoEntity entity) {
        return Video.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .category(entity.getCategory())
                .coverUrl(entity.getCoverUrl())
                .videoUrl(entity.getVideoUrl())
                .author(entity.getAuthor())
                .authorAvatar(entity.getAuthorAvatar())
                .durationSeconds(entity.getDurationSeconds())
                .playCount((long) entity.getPlayCount())
                .danmakuCount((long) entity.getDanmakuCount())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}

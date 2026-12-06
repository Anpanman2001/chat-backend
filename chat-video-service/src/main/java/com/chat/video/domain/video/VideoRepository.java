package com.chat.video.domain.video;

import java.util.List;
import java.util.Optional;

public interface VideoRepository {

    List<Video> findFeed(String category, int limit);

    Optional<Video> findById(Long id);

    Video save(Video video);

    void incrementPlayCount(Long id);
}

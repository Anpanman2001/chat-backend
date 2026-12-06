package com.chat.video.infrastructure.persistence.video;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VideoJpaRepository extends JpaRepository<VideoEntity, Long> {

    List<VideoEntity> findTop50ByOrderByCreatedAtDesc();

    List<VideoEntity> findTop50ByCategoryOrderByCreatedAtDesc(String category);

    @Modifying
    @Query("update VideoEntity v set v.playCount = v.playCount + 1 where v.id = :id")
    void incrementPlayCount(@Param("id") Long id);
}

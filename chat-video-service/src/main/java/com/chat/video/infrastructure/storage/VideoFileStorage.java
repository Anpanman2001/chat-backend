package com.chat.video.infrastructure.storage;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoFileStorage {

    private final VideoNormalizer normalizer;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public record StoredFile(String url, Path path) {}

    public StoredFile save(MultipartFile file) {
        if (file.isEmpty()) throw new IllegalArgumentException("视频文件不能为空");
        String extension = extensionOf(file, ".mp4");
        Path dir = Path.of(uploadDir, "videos").toAbsolutePath();
        String filename = UUID.randomUUID() + extension;
        Path target = write(file, dir, filename);
        return new StoredFile("/videos/" + filename, normalizer.normalize(target));
    }

    public String saveCover(MultipartFile cover) {
        if (cover == null || cover.isEmpty()) return null;
        String extension = extensionOf(cover, ".jpg");
        Path dir = Path.of(uploadDir, "videos", "generated-covers").toAbsolutePath();
        String filename = UUID.randomUUID() + extension;
        write(cover, dir, filename);
        return "/videos/generated-covers/" + filename;
    }

    private String extensionOf(MultipartFile file, String fallback) {
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if (!original.contains(".")) return fallback;
        return original.substring(original.lastIndexOf('.')).toLowerCase(Locale.ROOT);
    }

    private Path write(MultipartFile file, Path dir, String filename) {
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            file.transferTo(target);
            return target;
        } catch (IOException e) {
            throw new IllegalStateException("文件保存失败", e);
        }
    }
}

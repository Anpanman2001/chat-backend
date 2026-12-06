package com.chat.video.infrastructure.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

@Component
public class VideoFileStorage {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public String save(MultipartFile file) {
        if (file.isEmpty()) throw new IllegalArgumentException("视频文件不能为空");
        String original = file.getOriginalFilename() == null ? "clip.mp4" : file.getOriginalFilename();
        String extension = original.contains(".")
                ? original.substring(original.lastIndexOf('.')).toLowerCase(Locale.ROOT)
                : ".mp4";
        String filename = UUID.randomUUID() + extension;
        try {
            Path dir = Path.of(uploadDir, "videos").toAbsolutePath();
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename));
        } catch (IOException e) {
            throw new IllegalStateException("视频保存失败", e);
        }
        return "/videos/" + filename;
    }
}

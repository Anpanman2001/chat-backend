package com.chat.video.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

/**
 * 把上传的视频重封装成带索引的标准 MP4。
 *
 * <p>分片 MP4（fragmented MP4，缺少 mfra 索引）在 Android ExoPlayer 上 seek 会跳回开头，
 * 表现为拖动进度条松手后视频回到 0。用 ffmpeg 以 copy 模式重封装并写入 faststart 索引即可修复，
 * 不重新编码，因此没有画质损失。ffmpeg 不可用时保留原始文件，上传流程不中断。</p>
 */
@Component
public class VideoNormalizer {

    private static final Logger log = LoggerFactory.getLogger(VideoNormalizer.class);

    @Value("${app.ffmpeg.enabled:true}")
    private boolean enabled;

    @Value("${app.ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    private Boolean available;

    public Path normalize(Path source) {
        if (!enabled || !isAvailable()) {
            return source;
        }
        Path temp = source.resolveSibling(source.getFileName() + ".normalized.mp4");
        try {
            ProcessBuilder builder = new ProcessBuilder(
                    ffmpegPath, "-y", "-hide_banner", "-loglevel", "error",
                    "-i", source.toString(),
                    "-c", "copy", "-movflags", "+faststart",
                    temp.toString());
            builder.redirectErrorStream(true);
            Process process = builder.start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            boolean finished = process.waitFor(3, TimeUnit.MINUTES);
            if (finished && process.exitValue() == 0 && Files.size(temp) > 0) {
                Files.move(temp, source, StandardCopyOption.REPLACE_EXISTING);
                log.info("视频已规范化为可 seek 的标准 MP4: {}", source.getFileName());
            } else {
                log.warn("视频规范化失败，保留原始文件: {} {}",
                        source.getFileName(), output.trim());
            }
        } catch (IOException e) {
            log.warn("视频规范化失败，保留原始文件: {}", source.getFileName(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("视频规范化被中断，保留原始文件: {}", source.getFileName());
        } finally {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // 临时文件清理失败不影响上传结果
            }
        }
        return source;
    }

    private boolean isAvailable() {
        if (available != null) {
            return available;
        }
        if (ffmpegPath == null || ffmpegPath.isBlank()) {
            return available = false;
        }
        try {
            Process process = new ProcessBuilder(ffmpegPath, "-version")
                    .redirectErrorStream(true)
                    .start();
            available = process.waitFor(10, TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (IOException e) {
            available = false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            available = false;
        }
        if (!available) {
            log.warn("未找到可用的 ffmpeg（{}），上传的视频将跳过规范化", ffmpegPath);
        }
        return available;
    }
}

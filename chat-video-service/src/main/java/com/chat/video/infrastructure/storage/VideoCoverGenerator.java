package com.chat.video.infrastructure.storage;

import org.jcodec.api.FrameGrab;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.io.SeekableByteChannel;
import org.jcodec.scale.AWTUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/// 使用 JCodec 从视频首帧生成封面，不依赖外部 ffmpeg 或大型本地库。
@Component
public class VideoCoverGenerator {

    private static final int COVER_WIDTH = 640;
    private static final int COVER_HEIGHT = 360;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public String generateFirstFrame(Path videoPath) {
        try (SeekableByteChannel channel = NIOUtils.readableChannel(videoPath.toFile())) {
            FrameGrab grab = FrameGrab.createFrameGrab(channel);
            BufferedImage image = AWTUtil.toBufferedImage(grab.getNativeFrame());

            BufferedImage scaled = new BufferedImage(
                    COVER_WIDTH, COVER_HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = scaled.createGraphics();
            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(image, 0, 0, COVER_WIDTH, COVER_HEIGHT, null);
            graphics.dispose();

            Path dir = Path.of(uploadDir, "videos", "generated-covers").toAbsolutePath();
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + ".jpg";
            ImageIO.write(scaled, "jpg", dir.resolve(filename).toFile());
            return "/videos/generated-covers/" + filename;
        } catch (Exception e) {
            return "/videos/covers/cover-1.png";
        }
    }
}

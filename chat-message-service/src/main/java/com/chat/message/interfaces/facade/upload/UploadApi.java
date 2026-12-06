package com.chat.message.interfaces.facade.upload;

import com.chat.api.dto.response.UploadResponse;
import com.chat.message.infrastructure.upload.FileStorageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "上传")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UploadApi {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public UploadResponse upload(@RequestParam("image") MultipartFile image) {
        FileStorageService.StoredFile stored = fileStorageService.store(image);
        return new UploadResponse(stored.imageUrl(), stored.filename(), stored.size());
    }
}

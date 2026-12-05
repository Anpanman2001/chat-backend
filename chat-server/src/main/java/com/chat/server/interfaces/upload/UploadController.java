package com.chat.server.interfaces.upload;

import com.chat.server.application.dto.response.UploadResponse;
import com.chat.server.infrastructure.upload.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UploadController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public UploadResponse upload(@RequestParam("image") MultipartFile image) {
        FileStorageService.StoredFile stored = fileStorageService.store(image);
        return new UploadResponse(stored.imageUrl(), stored.filename(), stored.size());
    }
}

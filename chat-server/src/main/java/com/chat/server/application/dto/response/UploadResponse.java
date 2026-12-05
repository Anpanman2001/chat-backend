package com.chat.server.application.dto.response;

public record UploadResponse(String imageUrl, String filename, long size) {
}

package com.duoara.media.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UploadUrlRequest(
        @NotBlank(message = "Original file name is required")
        @Size(max = 500, message = "File name must be at most 500 characters")
        String originalName,

        @NotBlank(message = "MIME type is required")
        @Size(max = 150, message = "MIME type must be at most 150 characters")
        String mimeType,

        @Min(value = 1, message = "File size must be positive")
        long fileSize,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        Instant capturedAt
) {
}

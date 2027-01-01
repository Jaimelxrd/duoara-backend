package com.duoara.media.dto;

import com.duoara.media.entity.Media;
import com.duoara.media.entity.MediaStatus;

import java.time.Instant;
import java.util.UUID;

public record MediaResponse(
        UUID id,
        UUID spaceId,
        UUID uploadedBy,
        String uploadedByName,
        String originalName,
        String mimeType,
        long fileSize,
        String description,
        Instant capturedAt,
        MediaStatus status,
        Instant createdAt
) {
    public static MediaResponse from(Media media) {
        return new MediaResponse(
                media.getId(),
                media.getSpace().getId(),
                media.getUploadedBy().getId(),
                media.getUploadedBy().getName(),
                media.getOriginalName(),
                media.getMimeType(),
                media.getFileSize(),
                media.getDescription(),
                media.getCapturedAt(),
                media.getStatus(),
                media.getCreatedAt()
        );
    }
}

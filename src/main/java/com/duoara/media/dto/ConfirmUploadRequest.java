package com.duoara.media.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.UUID;

public record ConfirmUploadRequest(
        @NotNull(message = "mediaId is required")
        UUID mediaId,

        @PositiveOrZero(message = "fileSize must be zero or positive")
        Long fileSize
) {
}

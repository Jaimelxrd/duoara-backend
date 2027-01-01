package com.duoara.memory.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AttachMediaRequest(
        @NotNull(message = "mediaId is required")
        UUID mediaId
) {
}

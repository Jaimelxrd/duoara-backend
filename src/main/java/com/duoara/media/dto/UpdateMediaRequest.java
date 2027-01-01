package com.duoara.media.dto;

import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateMediaRequest(
        @Size(max = 500, message = "Original name must be at most 500 characters")
        String originalName,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        Instant capturedAt
) {
}

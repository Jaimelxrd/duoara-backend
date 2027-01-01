package com.duoara.media.dto;

import java.time.Instant;
import java.util.UUID;

public record UploadUrlResponse(
        UUID mediaId,
        String storageKey,
        String uploadUrl,
        Instant expiresAt
) {
}

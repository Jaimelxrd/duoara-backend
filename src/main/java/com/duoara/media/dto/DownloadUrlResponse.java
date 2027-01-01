package com.duoara.media.dto;

import java.time.Instant;
import java.util.UUID;

public record DownloadUrlResponse(
        UUID mediaId,
        String downloadUrl,
        Instant expiresAt
) {
}

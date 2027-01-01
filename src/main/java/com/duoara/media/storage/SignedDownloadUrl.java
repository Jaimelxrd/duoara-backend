package com.duoara.media.storage;

import java.time.Instant;

public record SignedDownloadUrl(
        String downloadUrl,
        Instant expiresAt
) {
}

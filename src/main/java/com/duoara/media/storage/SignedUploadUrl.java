package com.duoara.media.storage;

import java.time.Instant;

public record SignedUploadUrl(
        String uploadUrl,
        String storageKey,
        Instant expiresAt
) {
}

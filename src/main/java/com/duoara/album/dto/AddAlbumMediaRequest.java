package com.duoara.album.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddAlbumMediaRequest(
        @NotNull(message = "mediaId is required")
        UUID mediaId
) {
}

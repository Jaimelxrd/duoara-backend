package com.duoara.album.dto;

import com.duoara.album.entity.Album;

import java.time.Instant;
import java.util.UUID;

public record AlbumResponse(
        UUID id,
        UUID spaceId,
        UUID createdBy,
        String title,
        String description,
        UUID coverMediaId,
        Instant createdAt
) {
    public static AlbumResponse from(Album album) {
        return new AlbumResponse(
                album.getId(),
                album.getSpace().getId(),
                album.getCreatedBy().getId(),
                album.getTitle(),
                album.getDescription(),
                album.getCoverMedia() != null ? album.getCoverMedia().getId() : null,
                album.getCreatedAt()
        );
    }
}

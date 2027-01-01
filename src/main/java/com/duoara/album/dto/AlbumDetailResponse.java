package com.duoara.album.dto;

import com.duoara.album.entity.Album;
import com.duoara.media.dto.MediaResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AlbumDetailResponse(
        UUID id,
        UUID spaceId,
        UUID createdBy,
        String title,
        String description,
        UUID coverMediaId,
        Instant createdAt,
        List<MediaResponse> media
) {
    public static AlbumDetailResponse from(Album album, List<MediaResponse> media) {
        return new AlbumDetailResponse(
                album.getId(),
                album.getSpace().getId(),
                album.getCreatedBy().getId(),
                album.getTitle(),
                album.getDescription(),
                album.getCoverMedia() != null ? album.getCoverMedia().getId() : null,
                album.getCreatedAt(),
                media
        );
    }
}

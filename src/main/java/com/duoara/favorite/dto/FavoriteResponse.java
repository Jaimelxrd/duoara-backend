package com.duoara.favorite.dto;

import com.duoara.favorite.entity.Favorite;
import com.duoara.media.dto.MediaResponse;

import java.time.Instant;
import java.util.UUID;

public record FavoriteResponse(
        UUID id,
        UUID userId,
        MediaResponse media,
        Instant createdAt
) {
    public static FavoriteResponse from(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getId(),
                favorite.getUser().getId(),
                MediaResponse.from(favorite.getMedia()),
                favorite.getCreatedAt()
        );
    }
}

package com.duoara.space.dto;

import com.duoara.space.entity.Space;

import java.time.Instant;
import java.util.UUID;

public record SpaceResponse(
        UUID id,
        String name,
        String description,
        UUID ownerId,
        Instant createdAt
) {
    public static SpaceResponse from(Space space) {
        return new SpaceResponse(
                space.getId(),
                space.getName(),
                space.getDescription(),
                space.getOwner().getId(),
                space.getCreatedAt()
        );
    }
}

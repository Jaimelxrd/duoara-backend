package com.duoara.space.dto;

import com.duoara.space.entity.SpaceMember;
import com.duoara.space.entity.SpaceRole;

import java.time.Instant;
import java.util.UUID;

public record SpaceMemberResponse(
        UUID id,
        UUID userId,
        String name,
        String email,
        String profilePicture,
        SpaceRole role,
        Instant joinedAt
) {
    public static SpaceMemberResponse from(SpaceMember member) {
        return new SpaceMemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getUser().getName(),
                member.getUser().getEmail(),
                member.getUser().getProfilePicture(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}

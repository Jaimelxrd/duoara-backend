package com.duoara.invitation.dto;

import com.duoara.invitation.entity.Invitation;
import com.duoara.invitation.entity.InvitationStatus;

import java.time.Instant;
import java.util.UUID;

public record InvitationCreatedResponse(
        UUID id,
        UUID spaceId,
        String invitedEmail,
        String token,
        InvitationStatus status,
        Instant expiresAt,
        Instant createdAt
) {
    public static InvitationCreatedResponse from(Invitation invitation, String rawToken) {
        return new InvitationCreatedResponse(
                invitation.getId(),
                invitation.getSpace().getId(),
                invitation.getInvitedEmail(),
                rawToken,
                invitation.getStatus(),
                invitation.getExpiresAt(),
                invitation.getCreatedAt()
        );
    }
}

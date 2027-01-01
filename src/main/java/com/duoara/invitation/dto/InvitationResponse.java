package com.duoara.invitation.dto;

import com.duoara.invitation.entity.Invitation;
import com.duoara.invitation.entity.InvitationStatus;

import java.time.Instant;
import java.util.UUID;

public record InvitationResponse(
        UUID id,
        UUID spaceId,
        String spaceName,
        String invitedEmail,
        InvitationStatus status,
        Instant expiresAt,
        Instant createdAt
) {
    public static InvitationResponse from(Invitation invitation) {
        return new InvitationResponse(
                invitation.getId(),
                invitation.getSpace().getId(),
                invitation.getSpace().getName(),
                invitation.getInvitedEmail(),
                invitation.getStatus(),
                invitation.getExpiresAt(),
                invitation.getCreatedAt()
        );
    }
}

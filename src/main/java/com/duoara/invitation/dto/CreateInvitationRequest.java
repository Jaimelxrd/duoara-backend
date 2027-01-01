package com.duoara.invitation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateInvitationRequest(
        @NotBlank(message = "Invited email is required")
        @Email(message = "Invalid email format")
        String email,

        @Min(value = 1, message = "Expiration must be at least 1 hour")
        @Max(value = 720, message = "Expiration must be at most 720 hours (30 days)")
        Integer expiresInHours
) {
}

package com.duoara.invitation.service;

import com.duoara.common.util.TokenHashUtil;
import com.duoara.exception.BadRequestException;
import com.duoara.exception.ConflictException;
import com.duoara.exception.ForbiddenException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.invitation.dto.CreateInvitationRequest;
import com.duoara.invitation.dto.InvitationCreatedResponse;
import com.duoara.invitation.dto.InvitationResponse;
import com.duoara.invitation.entity.Invitation;
import com.duoara.invitation.entity.InvitationStatus;
import com.duoara.invitation.repository.InvitationRepository;
import com.duoara.security.SecurityUtils;
import com.duoara.space.entity.Space;
import com.duoara.space.entity.SpaceMember;
import com.duoara.space.entity.SpaceRole;
import com.duoara.space.repository.SpaceMemberRepository;
import com.duoara.space.service.SpaceAccessService;
import com.duoara.user.entity.User;
import com.duoara.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class InvitationService {

    private static final int DEFAULT_EXPIRATION_HOURS = 168; // 7 days

    private final InvitationRepository invitationRepository;
    private final SpaceAccessService spaceAccessService;
    private final SpaceMemberRepository spaceMemberRepository;
    private final UserRepository userRepository;

    public InvitationService(
            InvitationRepository invitationRepository,
            SpaceAccessService spaceAccessService,
            SpaceMemberRepository spaceMemberRepository,
            UserRepository userRepository
    ) {
        this.invitationRepository = invitationRepository;
        this.spaceAccessService = spaceAccessService;
        this.spaceMemberRepository = spaceMemberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public InvitationCreatedResponse createInvitation(UUID spaceId, CreateInvitationRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        SpaceMember ownerMembership = spaceAccessService.requireOwner(spaceId, currentUserId);
        Space space = ownerMembership.getSpace();

        String invitedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(invitedEmail).ifPresent(existingUser -> {
            if (spaceMemberRepository.existsBySpaceIdAndUserId(spaceId, existingUser.getId())) {
                throw new ConflictException("This user is already a member of the space");
            }
        });

        int hours = request.expiresInHours() != null ? request.expiresInHours() : DEFAULT_EXPIRATION_HOURS;
        String rawToken = TokenHashUtil.generateToken();
        Invitation invitation = new Invitation(
                space,
                invitedEmail,
                TokenHashUtil.sha256(rawToken),
                Instant.now().plus(Duration.ofHours(hours))
        );
        invitation = invitationRepository.save(invitation);
        return InvitationCreatedResponse.from(invitation, rawToken);
    }

    @Transactional(readOnly = true)
    public InvitationResponse getInvitation(String rawToken) {
        Invitation invitation = findByToken(rawToken);
        return InvitationResponse.from(invitation);
    }

    @Transactional
    public InvitationResponse acceptInvitation(String rawToken) {
        Invitation invitation = findPendingAndUnexpired(rawToken);
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!invitation.getInvitedEmail().equalsIgnoreCase(currentUser.getEmail())) {
            throw new ForbiddenException("This invitation was issued for a different email address");
        }

        UUID spaceId = invitation.getSpace().getId();
        if (!spaceMemberRepository.existsBySpaceIdAndUserId(spaceId, currentUserId)) {
            spaceMemberRepository.save(new SpaceMember(invitation.getSpace(), currentUser, SpaceRole.MEMBER));
        }

        invitation.setStatus(InvitationStatus.ACCEPTED);
        return InvitationResponse.from(invitationRepository.save(invitation));
    }

    @Transactional
    public InvitationResponse rejectInvitation(String rawToken) {
        Invitation invitation = findPendingAndUnexpired(rawToken);
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!invitation.getInvitedEmail().equalsIgnoreCase(currentUser.getEmail())) {
            throw new ForbiddenException("This invitation was issued for a different email address");
        }

        invitation.setStatus(InvitationStatus.REJECTED);
        return InvitationResponse.from(invitationRepository.save(invitation));
    }

    private Invitation findByToken(String rawToken) {
        String tokenHash = TokenHashUtil.sha256(rawToken);
        return invitationRepository.findByTokenHashWithSpace(tokenHash)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
    }

    private Invitation findPendingAndUnexpired(String rawToken) {
        Invitation invitation = findByToken(rawToken);
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new BadRequestException("Invitation is no longer pending");
        }
        if (invitation.getExpiresAt().isBefore(Instant.now())) {
            invitation.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
            throw new BadRequestException("Invitation has expired");
        }
        return invitation;
    }
}

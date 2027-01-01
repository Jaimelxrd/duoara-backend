package com.duoara.space.service;

import com.duoara.exception.BadRequestException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.security.SecurityUtils;
import com.duoara.space.dto.CreateSpaceRequest;
import com.duoara.space.dto.SpaceMemberResponse;
import com.duoara.space.dto.SpaceResponse;
import com.duoara.space.dto.UpdateSpaceRequest;
import com.duoara.space.entity.Space;
import com.duoara.space.entity.SpaceMember;
import com.duoara.space.entity.SpaceRole;
import com.duoara.space.repository.SpaceMemberRepository;
import com.duoara.space.repository.SpaceRepository;
import com.duoara.user.entity.User;
import com.duoara.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SpaceService {

    private final SpaceRepository spaceRepository;
    private final SpaceMemberRepository spaceMemberRepository;
    private final SpaceAccessService spaceAccessService;
    private final UserRepository userRepository;

    public SpaceService(
            SpaceRepository spaceRepository,
            SpaceMemberRepository spaceMemberRepository,
            SpaceAccessService spaceAccessService,
            UserRepository userRepository
    ) {
        this.spaceRepository = spaceRepository;
        this.spaceMemberRepository = spaceMemberRepository;
        this.spaceAccessService = spaceAccessService;
        this.userRepository = userRepository;
    }

    @Transactional
    public SpaceResponse createSpace(CreateSpaceRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        User owner = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Space space = new Space(request.name().trim(), trimToNull(request.description()), owner);
        space = spaceRepository.save(space);

        SpaceMember ownerMembership = new SpaceMember(space, owner, SpaceRole.OWNER);
        spaceMemberRepository.save(ownerMembership);

        return SpaceResponse.from(space);
    }

    @Transactional(readOnly = true)
    public List<SpaceResponse> listMySpaces() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        return spaceRepository.findAllByMemberUserId(currentUserId).stream()
                .map(SpaceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SpaceResponse getSpace(UUID spaceId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Space space = spaceAccessService.getSpaceIfMember(spaceId, currentUserId);
        return SpaceResponse.from(space);
    }

    @Transactional
    public SpaceResponse updateSpace(UUID spaceId, UpdateSpaceRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        SpaceMember membership = spaceAccessService.requireOwner(spaceId, currentUserId);
        Space space = membership.getSpace();
        space.setName(request.name().trim());
        space.setDescription(trimToNull(request.description()));
        return SpaceResponse.from(spaceRepository.save(space));
    }

    @Transactional
    public void deleteSpace(UUID spaceId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        SpaceMember membership = spaceAccessService.requireOwner(spaceId, currentUserId);
        spaceRepository.delete(membership.getSpace());
    }

    @Transactional(readOnly = true)
    public List<SpaceMemberResponse> listMembers(UUID spaceId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        spaceAccessService.requireMember(spaceId, currentUserId);
        return spaceMemberRepository.findAllBySpaceIdWithUser(spaceId).stream()
                .map(SpaceMemberResponse::from)
                .toList();
    }

    @Transactional
    public void removeMember(UUID spaceId, UUID targetUserId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        spaceAccessService.requireOwner(spaceId, currentUserId);
        if (currentUserId.equals(targetUserId)) {
            throw new BadRequestException("The space owner cannot remove themselves");
        }
        SpaceMember member = spaceMemberRepository.findBySpaceIdAndUserId(spaceId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in this space"));
        spaceMemberRepository.delete(member);
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

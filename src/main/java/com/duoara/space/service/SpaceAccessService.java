package com.duoara.space.service;

import com.duoara.exception.ForbiddenException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.space.entity.Space;
import com.duoara.space.entity.SpaceMember;
import com.duoara.space.entity.SpaceRole;
import com.duoara.space.repository.SpaceMemberRepository;
import com.duoara.space.repository.SpaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SpaceAccessService {

    private final SpaceRepository spaceRepository;
    private final SpaceMemberRepository spaceMemberRepository;

    public SpaceAccessService(SpaceRepository spaceRepository, SpaceMemberRepository spaceMemberRepository) {
        this.spaceRepository = spaceRepository;
        this.spaceMemberRepository = spaceMemberRepository;
    }

    @Transactional(readOnly = true)
    public SpaceMember requireMember(UUID spaceId, UUID userId) {
        if (!spaceRepository.existsById(spaceId)) {
            throw new ResourceNotFoundException("Space not found");
        }
        return spaceMemberRepository.findBySpaceIdAndUserId(spaceId, userId)
                .orElseThrow(() -> new ForbiddenException("You do not have access to this space"));
    }

    @Transactional(readOnly = true)
    public SpaceMember requireOwner(UUID spaceId, UUID userId) {
        SpaceMember member = requireMember(spaceId, userId);
        if (member.getRole() != SpaceRole.OWNER) {
            throw new ForbiddenException("Only the space owner can perform this action");
        }
        return member;
    }

    @Transactional(readOnly = true)
    public Space getSpaceIfMember(UUID spaceId, UUID userId) {
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found"));
        if (!spaceMemberRepository.existsBySpaceIdAndUserId(spaceId, userId)) {
            throw new ForbiddenException("You do not have access to this space");
        }
        return space;
    }
}

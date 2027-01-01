package com.duoara.memory.service;

import com.duoara.common.dto.PageResponse;
import com.duoara.exception.ConflictException;
import com.duoara.exception.ForbiddenException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.media.dto.MediaResponse;
import com.duoara.media.entity.Media;
import com.duoara.media.repository.MediaRepository;
import com.duoara.memory.dto.*;
import com.duoara.memory.entity.Memory;
import com.duoara.memory.entity.MemoryMedia;
import com.duoara.memory.repository.MemoryMediaRepository;
import com.duoara.memory.repository.MemoryRepository;
import com.duoara.security.SecurityUtils;
import com.duoara.space.entity.Space;
import com.duoara.space.entity.SpaceMember;
import com.duoara.space.entity.SpaceRole;
import com.duoara.space.service.SpaceAccessService;
import com.duoara.user.entity.User;
import com.duoara.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final MemoryMediaRepository memoryMediaRepository;
    private final MediaRepository mediaRepository;
    private final SpaceAccessService spaceAccessService;
    private final UserRepository userRepository;

    public MemoryService(
            MemoryRepository memoryRepository,
            MemoryMediaRepository memoryMediaRepository,
            MediaRepository mediaRepository,
            SpaceAccessService spaceAccessService,
            UserRepository userRepository
    ) {
        this.memoryRepository = memoryRepository;
        this.memoryMediaRepository = memoryMediaRepository;
        this.mediaRepository = mediaRepository;
        this.spaceAccessService = spaceAccessService;
        this.userRepository = userRepository;
    }

    @Transactional
    public MemoryResponse createMemory(UUID spaceId, CreateMemoryRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Space space = spaceAccessService.getSpaceIfMember(spaceId, currentUserId);
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Memory memory = new Memory(
                space,
                creator,
                request.title().trim(),
                trimToNull(request.description()),
                request.eventDate(),
                trimToNull(request.locationName()),
                request.latitude(),
                request.longitude()
        );
        return MemoryResponse.from(memoryRepository.save(memory));
    }

    @Transactional(readOnly = true)
    public PageResponse<MemoryResponse> listMemories(UUID spaceId, Pageable pageable) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        spaceAccessService.requireMember(spaceId, currentUserId);

        Page<MemoryResponse> page = memoryRepository
                .findAllBySpaceIdOrderByEventDateDescCreatedAtDesc(spaceId, pageable)
                .map(MemoryResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public MemoryDetailResponse getMemory(UUID memoryId) {
        Memory memory = findMemoryWithMemberCheck(memoryId);
        List<MemoryMedia> items = memoryMediaRepository.findAllByMemoryIdWithMedia(memoryId);
        List<MediaResponse> mediaList = items.stream()
                .map(mm -> MediaResponse.from(mm.getMedia()))
                .toList();

        Set<String> contributors = new LinkedHashSet<>();
        contributors.add(memory.getCreatedBy().getName());
        items.forEach(mm -> contributors.add(mm.getMedia().getUploadedBy().getName()));

        return MemoryDetailResponse.from(memory, mediaList, List.copyOf(contributors));
    }

    @Transactional
    public MemoryResponse updateMemory(UUID memoryId, UpdateMemoryRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Memory memory = memoryRepository.findByIdWithDetails(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));
        SpaceMember membership = spaceAccessService.requireMember(memory.getSpace().getId(), currentUserId);
        requireAuthorOrOwner(memory, currentUserId, membership);

        memory.setTitle(request.title().trim());
        memory.setDescription(trimToNull(request.description()));
        memory.setEventDate(request.eventDate());
        memory.setLocationName(trimToNull(request.locationName()));
        memory.setLatitude(request.latitude());
        memory.setLongitude(request.longitude());
        return MemoryResponse.from(memoryRepository.save(memory));
    }

    @Transactional
    public void deleteMemory(UUID memoryId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Memory memory = memoryRepository.findByIdWithDetails(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));
        SpaceMember membership = spaceAccessService.requireMember(memory.getSpace().getId(), currentUserId);
        requireAuthorOrOwner(memory, currentUserId, membership);
        memoryRepository.delete(memory);
    }

    @Transactional
    public MemoryDetailResponse attachMedia(UUID memoryId, AttachMediaRequest request) {
        Memory memory = findMemoryWithMemberCheck(memoryId);
        Media media = mediaRepository.findByIdWithDetails(request.mediaId())
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));

        if (!media.getSpace().getId().equals(memory.getSpace().getId())) {
            throw new ForbiddenException("Media and memory must belong to the same space");
        }
        if (memoryMediaRepository.existsByMemoryIdAndMediaId(memoryId, media.getId())) {
            throw new ConflictException("Media is already attached to this memory");
        }

        memoryMediaRepository.save(new MemoryMedia(memory, media));
        return getMemory(memoryId);
    }

    @Transactional
    public void detachMedia(UUID memoryId, UUID mediaId) {
        findMemoryWithMemberCheck(memoryId);
        MemoryMedia relation = memoryMediaRepository.findByMemoryIdAndMediaId(memoryId, mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media is not attached to this memory"));
        memoryMediaRepository.delete(relation);
    }

    @Transactional(readOnly = true)
    public Memory findMemoryWithMemberCheck(UUID memoryId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Memory memory = memoryRepository.findByIdWithDetails(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));
        spaceAccessService.requireMember(memory.getSpace().getId(), currentUserId);
        return memory;
    }

    private void requireAuthorOrOwner(Memory memory, UUID userId, SpaceMember membership) {
        if (!memory.getCreatedBy().getId().equals(userId) && membership.getRole() != SpaceRole.OWNER) {
            throw new ForbiddenException("Only the author or space owner can modify this memory");
        }
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

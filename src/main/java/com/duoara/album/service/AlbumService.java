package com.duoara.album.service;

import com.duoara.album.dto.*;
import com.duoara.album.entity.Album;
import com.duoara.album.entity.AlbumMedia;
import com.duoara.album.repository.AlbumMediaRepository;
import com.duoara.album.repository.AlbumRepository;
import com.duoara.common.dto.PageResponse;
import com.duoara.exception.ConflictException;
import com.duoara.exception.ForbiddenException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.media.dto.MediaResponse;
import com.duoara.media.entity.Media;
import com.duoara.media.repository.MediaRepository;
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

import java.util.List;
import java.util.UUID;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final AlbumMediaRepository albumMediaRepository;
    private final MediaRepository mediaRepository;
    private final SpaceAccessService spaceAccessService;
    private final UserRepository userRepository;

    public AlbumService(
            AlbumRepository albumRepository,
            AlbumMediaRepository albumMediaRepository,
            MediaRepository mediaRepository,
            SpaceAccessService spaceAccessService,
            UserRepository userRepository
    ) {
        this.albumRepository = albumRepository;
        this.albumMediaRepository = albumMediaRepository;
        this.mediaRepository = mediaRepository;
        this.spaceAccessService = spaceAccessService;
        this.userRepository = userRepository;
    }

    @Transactional
    public AlbumResponse createAlbum(UUID spaceId, CreateAlbumRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Space space = spaceAccessService.getSpaceIfMember(spaceId, currentUserId);
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Media coverMedia = resolveCoverMedia(spaceId, request.coverMediaId());
        Album album = new Album(space, creator, request.title().trim(), trimToNull(request.description()), coverMedia);
        return AlbumResponse.from(albumRepository.save(album));
    }

    @Transactional(readOnly = true)
    public PageResponse<AlbumResponse> listAlbums(UUID spaceId, Pageable pageable) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        spaceAccessService.requireMember(spaceId, currentUserId);

        Page<AlbumResponse> page = albumRepository
                .findAllBySpaceIdOrderByCreatedAtDesc(spaceId, pageable)
                .map(AlbumResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public AlbumDetailResponse getAlbum(UUID albumId) {
        Album album = findAlbumWithMemberCheck(albumId);
        List<MediaResponse> mediaList = albumMediaRepository.findAllByAlbumIdWithMedia(albumId).stream()
                .map(am -> MediaResponse.from(am.getMedia()))
                .toList();
        return AlbumDetailResponse.from(album, mediaList);
    }

    @Transactional
    public AlbumResponse updateAlbum(UUID albumId, UpdateAlbumRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Album album = albumRepository.findByIdWithDetails(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        SpaceMember membership = spaceAccessService.requireMember(album.getSpace().getId(), currentUserId);
        requireAuthorOrOwner(album, currentUserId, membership);

        album.setTitle(request.title().trim());
        album.setDescription(trimToNull(request.description()));
        album.setCoverMedia(resolveCoverMedia(album.getSpace().getId(), request.coverMediaId()));
        return AlbumResponse.from(albumRepository.save(album));
    }

    @Transactional
    public void deleteAlbum(UUID albumId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Album album = albumRepository.findByIdWithDetails(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        SpaceMember membership = spaceAccessService.requireMember(album.getSpace().getId(), currentUserId);
        requireAuthorOrOwner(album, currentUserId, membership);
        albumRepository.delete(album);
    }

    @Transactional
    public AlbumDetailResponse addMedia(UUID albumId, AddAlbumMediaRequest request) {
        Album album = findAlbumWithMemberCheck(albumId);
        Media media = mediaRepository.findByIdWithDetails(request.mediaId())
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));

        if (!media.getSpace().getId().equals(album.getSpace().getId())) {
            throw new ForbiddenException("Media and album must belong to the same space");
        }
        if (albumMediaRepository.existsByAlbumIdAndMediaId(albumId, media.getId())) {
            throw new ConflictException("Media is already in this album");
        }

        albumMediaRepository.save(new AlbumMedia(album, media));
        return getAlbum(albumId);
    }

    @Transactional
    public void removeMedia(UUID albumId, UUID mediaId) {
        findAlbumWithMemberCheck(albumId);
        AlbumMedia relation = albumMediaRepository.findByAlbumIdAndMediaId(albumId, mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media is not in this album"));
        albumMediaRepository.delete(relation);
    }

    private Album findAlbumWithMemberCheck(UUID albumId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Album album = albumRepository.findByIdWithDetails(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        spaceAccessService.requireMember(album.getSpace().getId(), currentUserId);
        return album;
    }

    private Media resolveCoverMedia(UUID spaceId, UUID coverMediaId) {
        if (coverMediaId == null) {
            return null;
        }
        Media media = mediaRepository.findByIdWithDetails(coverMediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cover media not found"));
        if (!media.getSpace().getId().equals(spaceId)) {
            throw new ForbiddenException("Cover media must belong to the same space");
        }
        return media;
    }

    private void requireAuthorOrOwner(Album album, UUID userId, SpaceMember membership) {
        if (!album.getCreatedBy().getId().equals(userId) && membership.getRole() != SpaceRole.OWNER) {
            throw new ForbiddenException("Only the author or space owner can modify this album");
        }
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

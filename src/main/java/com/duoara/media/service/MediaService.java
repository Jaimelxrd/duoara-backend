package com.duoara.media.service;

import com.duoara.album.repository.AlbumMediaRepository;
import com.duoara.album.repository.AlbumRepository;
import com.duoara.capsule.repository.CapsuleMediaRepository;
import com.duoara.comment.repository.CommentRepository;
import com.duoara.common.dto.PageResponse;
import com.duoara.exception.BadRequestException;
import com.duoara.exception.ForbiddenException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.favorite.repository.FavoriteRepository;
import com.duoara.media.dto.*;
import com.duoara.media.entity.Media;
import com.duoara.media.entity.MediaStatus;
import com.duoara.media.repository.MediaRepository;
import com.duoara.media.storage.SignedDownloadUrl;
import com.duoara.media.storage.SignedUploadUrl;
import com.duoara.media.storage.StorageService;
import com.duoara.memory.repository.MemoryMediaRepository;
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

import java.util.Locale;
import java.util.UUID;

@Service
public class MediaService {

    private static final int DEFAULT_DOWNLOAD_TTL_SECONDS = 900;

    private final MediaRepository mediaRepository;
    private final AlbumRepository albumRepository;
    private final AlbumMediaRepository albumMediaRepository;
    private final MemoryMediaRepository memoryMediaRepository;
    private final CommentRepository commentRepository;
    private final FavoriteRepository favoriteRepository;
    private final CapsuleMediaRepository capsuleMediaRepository;
    private final SpaceAccessService spaceAccessService;
    private final StorageService storageService;
    private final UserRepository userRepository;

    public MediaService(
            MediaRepository mediaRepository,
            AlbumRepository albumRepository,
            AlbumMediaRepository albumMediaRepository,
            MemoryMediaRepository memoryMediaRepository,
            CommentRepository commentRepository,
            FavoriteRepository favoriteRepository,
            CapsuleMediaRepository capsuleMediaRepository,
            SpaceAccessService spaceAccessService,
            StorageService storageService,
            UserRepository userRepository
    ) {
        this.mediaRepository = mediaRepository;
        this.albumRepository = albumRepository;
        this.albumMediaRepository = albumMediaRepository;
        this.memoryMediaRepository = memoryMediaRepository;
        this.commentRepository = commentRepository;
        this.favoriteRepository = favoriteRepository;
        this.capsuleMediaRepository = capsuleMediaRepository;
        this.spaceAccessService = spaceAccessService;
        this.storageService = storageService;
        this.userRepository = userRepository;
    }

    @Transactional
    public UploadUrlResponse requestUploadUrl(UUID spaceId, UploadUrlRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Space space = spaceAccessService.getSpaceIfMember(spaceId, currentUserId);
        User uploader = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String sanitizedName = sanitizeFilename(request.originalName());
        String tempStorageKey = "spaces/" + spaceId + "/" + UUID.randomUUID() + "/" + sanitizedName;

        Media media = new Media(
                space,
                uploader,
                request.originalName().trim(),
                tempStorageKey,
                request.mimeType().trim().toLowerCase(Locale.ROOT),
                request.fileSize(),
                trimToNull(request.description()),
                request.capturedAt(),
                MediaStatus.PENDING
        );
        media = mediaRepository.save(media);

        SignedUploadUrl signed = storageService.createSignedUploadUrl(media.getStorageKey(), media.getMimeType());
        return new UploadUrlResponse(media.getId(), media.getStorageKey(), signed.uploadUrl(), signed.expiresAt());
    }

    @Transactional
    public MediaResponse confirmUpload(UUID spaceId, ConfirmUploadRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        SpaceMember membership = spaceAccessService.requireMember(spaceId, currentUserId);

        Media media = mediaRepository.findByIdWithDetails(request.mediaId())
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));

        if (!media.getSpace().getId().equals(spaceId)) {
            throw new ForbiddenException("Media does not belong to this space");
        }
        if (!media.getUploadedBy().getId().equals(currentUserId) && membership.getRole() != SpaceRole.OWNER) {
            throw new ForbiddenException("Only the uploader or space owner can confirm this upload");
        }
        if (!storageService.objectExists(media.getStorageKey())) {
            throw new BadRequestException("Uploaded file was not found in storage");
        }

        if (request.fileSize() != null) {
            media.setFileSize(request.fileSize());
        }
        media.setStatus(MediaStatus.READY);
        return MediaResponse.from(mediaRepository.save(media));
    }

    @Transactional(readOnly = true)
    public PageResponse<MediaResponse> listMedia(UUID spaceId, String type, String search, Pageable pageable) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        spaceAccessService.requireMember(spaceId, currentUserId);

        String mimePrefix = mapTypeToMimePrefix(type);
        String normalizedSearch = trimToNull(search);

        Page<MediaResponse> page = mediaRepository
                .findBySpaceAndFilters(spaceId, MediaStatus.READY, mimePrefix, normalizedSearch, pageable)
                .map(MediaResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public MediaResponse getMedia(UUID mediaId) {
        Media media = findMediaWithMemberCheck(mediaId);
        return MediaResponse.from(media);
    }

    @Transactional(readOnly = true)
    public DownloadUrlResponse getDownloadUrl(UUID mediaId) {
        Media media = findMediaWithMemberCheck(mediaId);
        if (media.getStatus() != MediaStatus.READY) {
            throw new BadRequestException("Media upload has not been confirmed yet");
        }
        SignedDownloadUrl signed = storageService.createSignedDownloadUrl(
                media.getStorageKey(),
                DEFAULT_DOWNLOAD_TTL_SECONDS
        );
        return new DownloadUrlResponse(media.getId(), signed.downloadUrl(), signed.expiresAt());
    }

    @Transactional
    public MediaResponse updateMedia(UUID mediaId, UpdateMediaRequest request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Media media = mediaRepository.findByIdWithDetails(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));
        SpaceMember membership = spaceAccessService.requireMember(media.getSpace().getId(), currentUserId);
        requireAuthorOrOwner(media, currentUserId, membership);

        if (request.originalName() != null && !request.originalName().isBlank()) {
            media.setOriginalName(request.originalName().trim());
        }
        if (request.description() != null) {
            media.setDescription(trimToNull(request.description()));
        }
        if (request.capturedAt() != null) {
            media.setCapturedAt(request.capturedAt());
        }
        return MediaResponse.from(mediaRepository.save(media));
    }

    @Transactional
    public void deleteMedia(UUID mediaId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Media media = mediaRepository.findByIdWithDetails(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));
        SpaceMember membership = spaceAccessService.requireMember(media.getSpace().getId(), currentUserId);
        requireAuthorOrOwner(media, currentUserId, membership);

        storageService.deleteObject(media.getStorageKey());
        albumRepository.clearCoverMedia(mediaId);
        albumMediaRepository.deleteAllByMediaId(mediaId);
        memoryMediaRepository.deleteAllByMediaId(mediaId);
        commentRepository.deleteAllByMediaId(mediaId);
        favoriteRepository.deleteAllByMediaId(mediaId);
        capsuleMediaRepository.deleteAllByMediaId(mediaId);
        mediaRepository.delete(media);
    }

    @Transactional(readOnly = true)
    public Media findMediaWithMemberCheck(UUID mediaId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Media media = mediaRepository.findByIdWithDetails(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));
        spaceAccessService.requireMember(media.getSpace().getId(), currentUserId);
        return media;
    }

    private void requireAuthorOrOwner(Media media, UUID userId, SpaceMember membership) {
        if (!media.getUploadedBy().getId().equals(userId) && membership.getRole() != SpaceRole.OWNER) {
            throw new ForbiddenException("Only the author or space owner can modify this media");
        }
    }

    private String sanitizeFilename(String filename) {
        String base = filename.replace('\\', '/');
        int lastSlash = base.lastIndexOf('/');
        if (lastSlash >= 0) {
            base = base.substring(lastSlash + 1);
        }
        String sanitized = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "file" : sanitized;
    }

    private String mapTypeToMimePrefix(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        return switch (type.trim().toLowerCase(Locale.ROOT)) {
            case "image", "photo" -> "image/";
            case "video" -> "video/";
            case "document", "pdf" -> "application/";
            default -> throw new BadRequestException("Unsupported media type filter: " + type);
        };
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

package com.duoara.favorite.service;

import com.duoara.common.dto.PageResponse;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.favorite.dto.FavoriteResponse;
import com.duoara.favorite.entity.Favorite;
import com.duoara.favorite.repository.FavoriteRepository;
import com.duoara.media.entity.Media;
import com.duoara.media.service.MediaService;
import com.duoara.security.SecurityUtils;
import com.duoara.space.service.SpaceAccessService;
import com.duoara.user.entity.User;
import com.duoara.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final MediaService mediaService;
    private final SpaceAccessService spaceAccessService;
    private final UserRepository userRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            MediaService mediaService,
            SpaceAccessService spaceAccessService,
            UserRepository userRepository
    ) {
        this.favoriteRepository = favoriteRepository;
        this.mediaService = mediaService;
        this.spaceAccessService = spaceAccessService;
        this.userRepository = userRepository;
    }

    @Transactional
    public FavoriteResponse addFavorite(UUID mediaId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Media media = mediaService.findMediaWithMemberCheck(mediaId);
        Favorite favorite = favoriteRepository.findByUserIdAndMediaId(currentUserId, mediaId)
                .orElseGet(() -> {
                    User user = userRepository.findById(currentUserId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                    return favoriteRepository.save(new Favorite(user, media));
                });
        return FavoriteResponse.from(favorite);
    }

    @Transactional
    public void removeFavorite(UUID mediaId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        mediaService.findMediaWithMemberCheck(mediaId);
        favoriteRepository.findByUserIdAndMediaId(currentUserId, mediaId)
                .ifPresent(favoriteRepository::delete);
    }

    @Transactional(readOnly = true)
    public PageResponse<FavoriteResponse> listFavorites(UUID spaceId, Pageable pageable) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        spaceAccessService.requireMember(spaceId, currentUserId);
        Page<FavoriteResponse> page = favoriteRepository
                .findAllByUserIdAndSpaceId(currentUserId, spaceId, pageable)
                .map(FavoriteResponse::from);
        return PageResponse.from(page);
    }
}

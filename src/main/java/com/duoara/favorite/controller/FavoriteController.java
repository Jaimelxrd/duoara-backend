package com.duoara.favorite.controller;

import com.duoara.common.dto.PageResponse;
import com.duoara.favorite.dto.FavoriteResponse;
import com.duoara.favorite.service.FavoriteService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/media/{mediaId}/favorite")
    public ResponseEntity<FavoriteResponse> addFavorite(@PathVariable UUID mediaId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoriteService.addFavorite(mediaId));
    }

    @DeleteMapping("/media/{mediaId}/favorite")
    public ResponseEntity<Void> removeFavorite(@PathVariable UUID mediaId) {
        favoriteService.removeFavorite(mediaId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/spaces/{spaceId}/favorites")
    public ResponseEntity<PageResponse<FavoriteResponse>> listFavorites(
            @PathVariable UUID spaceId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(favoriteService.listFavorites(spaceId, pageable));
    }
}

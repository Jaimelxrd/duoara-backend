package com.duoara.album.controller;

import com.duoara.album.dto.*;
import com.duoara.album.service.AlbumService;
import com.duoara.common.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @PostMapping("/spaces/{spaceId}/albums")
    public ResponseEntity<AlbumResponse> createAlbum(
            @PathVariable UUID spaceId,
            @Valid @RequestBody CreateAlbumRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(albumService.createAlbum(spaceId, request));
    }

    @GetMapping("/spaces/{spaceId}/albums")
    public ResponseEntity<PageResponse<AlbumResponse>> listAlbums(
            @PathVariable UUID spaceId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(albumService.listAlbums(spaceId, pageable));
    }

    @GetMapping("/albums/{id}")
    public ResponseEntity<AlbumDetailResponse> getAlbum(@PathVariable UUID id) {
        return ResponseEntity.ok(albumService.getAlbum(id));
    }

    @PutMapping("/albums/{id}")
    public ResponseEntity<AlbumResponse> updateAlbum(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAlbumRequest request
    ) {
        return ResponseEntity.ok(albumService.updateAlbum(id, request));
    }

    @DeleteMapping("/albums/{id}")
    public ResponseEntity<Void> deleteAlbum(@PathVariable UUID id) {
        albumService.deleteAlbum(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/albums/{id}/media")
    public ResponseEntity<AlbumDetailResponse> addMedia(
            @PathVariable UUID id,
            @Valid @RequestBody AddAlbumMediaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(albumService.addMedia(id, request));
    }

    @DeleteMapping("/albums/{id}/media/{mediaId}")
    public ResponseEntity<Void> removeMedia(@PathVariable UUID id, @PathVariable UUID mediaId) {
        albumService.removeMedia(id, mediaId);
        return ResponseEntity.noContent().build();
    }
}

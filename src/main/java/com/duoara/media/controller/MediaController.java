package com.duoara.media.controller;

import com.duoara.common.dto.PageResponse;
import com.duoara.media.dto.*;
import com.duoara.media.service.MediaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/spaces/{spaceId}/media/upload-url")
    public ResponseEntity<UploadUrlResponse> requestUploadUrl(
            @PathVariable UUID spaceId,
            @Valid @RequestBody UploadUrlRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mediaService.requestUploadUrl(spaceId, request));
    }

    @PostMapping("/spaces/{spaceId}/media/confirm")
    public ResponseEntity<MediaResponse> confirmUpload(
            @PathVariable UUID spaceId,
            @Valid @RequestBody ConfirmUploadRequest request
    ) {
        return ResponseEntity.ok(mediaService.confirmUpload(spaceId, request));
    }

    @GetMapping("/spaces/{spaceId}/media")
    public ResponseEntity<PageResponse<MediaResponse>> listMedia(
            @PathVariable UUID spaceId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(mediaService.listMedia(spaceId, type, search, pageable));
    }

    @GetMapping("/media/{id}")
    public ResponseEntity<MediaResponse> getMedia(@PathVariable UUID id) {
        return ResponseEntity.ok(mediaService.getMedia(id));
    }

    @GetMapping("/media/{id}/download-url")
    public ResponseEntity<DownloadUrlResponse> getDownloadUrl(@PathVariable UUID id) {
        return ResponseEntity.ok(mediaService.getDownloadUrl(id));
    }

    @PutMapping("/media/{id}")
    public ResponseEntity<MediaResponse> updateMedia(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMediaRequest request
    ) {
        return ResponseEntity.ok(mediaService.updateMedia(id, request));
    }

    @DeleteMapping("/media/{id}")
    public ResponseEntity<Void> deleteMedia(@PathVariable UUID id) {
        mediaService.deleteMedia(id);
        return ResponseEntity.noContent().build();
    }
}

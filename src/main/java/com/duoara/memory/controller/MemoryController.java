package com.duoara.memory.controller;

import com.duoara.common.dto.PageResponse;
import com.duoara.memory.dto.*;
import com.duoara.memory.service.MemoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class MemoryController {

    private final MemoryService memoryService;

    public MemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @PostMapping("/spaces/{spaceId}/memories")
    public ResponseEntity<MemoryResponse> createMemory(
            @PathVariable UUID spaceId,
            @Valid @RequestBody CreateMemoryRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memoryService.createMemory(spaceId, request));
    }

    @GetMapping("/spaces/{spaceId}/memories")
    public ResponseEntity<PageResponse<MemoryResponse>> listMemories(
            @PathVariable UUID spaceId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(memoryService.listMemories(spaceId, pageable));
    }

    @GetMapping("/memories/{id}")
    public ResponseEntity<MemoryDetailResponse> getMemory(@PathVariable UUID id) {
        return ResponseEntity.ok(memoryService.getMemory(id));
    }

    @PutMapping("/memories/{id}")
    public ResponseEntity<MemoryResponse> updateMemory(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMemoryRequest request
    ) {
        return ResponseEntity.ok(memoryService.updateMemory(id, request));
    }

    @DeleteMapping("/memories/{id}")
    public ResponseEntity<Void> deleteMemory(@PathVariable UUID id) {
        memoryService.deleteMemory(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/memories/{id}/media")
    public ResponseEntity<MemoryDetailResponse> attachMedia(
            @PathVariable UUID id,
            @Valid @RequestBody AttachMediaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memoryService.attachMedia(id, request));
    }

    @DeleteMapping("/memories/{id}/media/{mediaId}")
    public ResponseEntity<Void> detachMedia(@PathVariable UUID id, @PathVariable UUID mediaId) {
        memoryService.detachMedia(id, mediaId);
        return ResponseEntity.noContent().build();
    }
}

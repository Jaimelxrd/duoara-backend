package com.duoara.space.controller;

import com.duoara.space.dto.CreateSpaceRequest;
import com.duoara.space.dto.SpaceMemberResponse;
import com.duoara.space.dto.SpaceResponse;
import com.duoara.space.dto.UpdateSpaceRequest;
import com.duoara.space.service.SpaceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/spaces")
public class SpaceController {

    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @PostMapping
    public ResponseEntity<SpaceResponse> createSpace(@Valid @RequestBody CreateSpaceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(spaceService.createSpace(request));
    }

    @GetMapping
    public ResponseEntity<List<SpaceResponse>> listSpaces() {
        return ResponseEntity.ok(spaceService.listMySpaces());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpaceResponse> getSpace(@PathVariable UUID id) {
        return ResponseEntity.ok(spaceService.getSpace(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpaceResponse> updateSpace(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSpaceRequest request
    ) {
        return ResponseEntity.ok(spaceService.updateSpace(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpace(@PathVariable UUID id) {
        spaceService.deleteSpace(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<SpaceMemberResponse>> listMembers(@PathVariable UUID id) {
        return ResponseEntity.ok(spaceService.listMembers(id));
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable UUID id, @PathVariable UUID userId) {
        spaceService.removeMember(id, userId);
        return ResponseEntity.noContent().build();
    }
}

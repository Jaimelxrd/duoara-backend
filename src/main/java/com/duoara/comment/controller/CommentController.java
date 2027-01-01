package com.duoara.comment.controller;

import com.duoara.comment.dto.CommentResponse;
import com.duoara.comment.dto.CreateCommentRequest;
import com.duoara.comment.service.CommentService;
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
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/media/{mediaId}/comments")
    public ResponseEntity<CommentResponse> addMediaComment(
            @PathVariable UUID mediaId,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addMediaComment(mediaId, request));
    }

    @GetMapping("/media/{mediaId}/comments")
    public ResponseEntity<PageResponse<CommentResponse>> listMediaComments(
            @PathVariable UUID mediaId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(commentService.listMediaComments(mediaId, pageable));
    }

    @PostMapping("/memories/{memoryId}/comments")
    public ResponseEntity<CommentResponse> addMemoryComment(
            @PathVariable UUID memoryId,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addMemoryComment(memoryId, request));
    }

    @GetMapping("/memories/{memoryId}/comments")
    public ResponseEntity<PageResponse<CommentResponse>> listMemoryComments(
            @PathVariable UUID memoryId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(commentService.listMemoryComments(memoryId, pageable));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable UUID id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
}

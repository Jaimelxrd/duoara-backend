package com.duoara.comment.dto;

import com.duoara.comment.entity.Comment;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID userId,
        String authorName,
        UUID mediaId,
        UUID memoryId,
        String content,
        Instant createdAt
) {
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getUser().getId(),
                comment.getUser().getName(),
                comment.getMedia() != null ? comment.getMedia().getId() : null,
                comment.getMemory() != null ? comment.getMemory().getId() : null,
                comment.getContent(),
                comment.getCreatedAt()
        );
    }
}

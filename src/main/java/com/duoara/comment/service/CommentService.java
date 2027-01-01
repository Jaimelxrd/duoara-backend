package com.duoara.comment.service;

import com.duoara.comment.dto.CommentResponse;
import com.duoara.comment.dto.CreateCommentRequest;
import com.duoara.comment.entity.Comment;
import com.duoara.comment.repository.CommentRepository;
import com.duoara.common.dto.PageResponse;
import com.duoara.exception.ForbiddenException;
import com.duoara.exception.ResourceNotFoundException;
import com.duoara.media.entity.Media;
import com.duoara.media.service.MediaService;
import com.duoara.memory.entity.Memory;
import com.duoara.memory.service.MemoryService;
import com.duoara.security.SecurityUtils;
import com.duoara.space.entity.SpaceMember;
import com.duoara.space.entity.SpaceRole;
import com.duoara.space.service.SpaceAccessService;
import com.duoara.user.entity.User;
import com.duoara.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final MediaService mediaService;
    private final MemoryService memoryService;
    private final SpaceAccessService spaceAccessService;
    private final UserRepository userRepository;

    public CommentService(
            CommentRepository commentRepository,
            MediaService mediaService,
            MemoryService memoryService,
            SpaceAccessService spaceAccessService,
            UserRepository userRepository
    ) {
        this.commentRepository = commentRepository;
        this.mediaService = mediaService;
        this.memoryService = memoryService;
        this.spaceAccessService = spaceAccessService;
        this.userRepository = userRepository;
    }

    @Transactional
    public CommentResponse addMediaComment(UUID mediaId, CreateCommentRequest request) {
        Media media = mediaService.findMediaWithMemberCheck(mediaId);
        User author = getCurrentUser();
        Comment comment = Comment.forMedia(author, media, request.content().trim());
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> listMediaComments(UUID mediaId, Pageable pageable) {
        mediaService.findMediaWithMemberCheck(mediaId);
        Page<CommentResponse> page = commentRepository.findAllByMediaId(mediaId, pageable)
                .map(CommentResponse::from);
        return PageResponse.from(page);
    }

    @Transactional
    public CommentResponse addMemoryComment(UUID memoryId, CreateCommentRequest request) {
        Memory memory = memoryService.findMemoryWithMemberCheck(memoryId);
        User author = getCurrentUser();
        Comment comment = Comment.forMemory(author, memory, request.content().trim());
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> listMemoryComments(UUID memoryId, Pageable pageable) {
        memoryService.findMemoryWithMemberCheck(memoryId);
        Page<CommentResponse> page = commentRepository.findAllByMemoryId(memoryId, pageable)
                .map(CommentResponse::from);
        return PageResponse.from(page);
    }

    @Transactional
    public void deleteComment(UUID commentId) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Comment comment = commentRepository.findByIdWithContext(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        UUID spaceId = comment.getMedia() != null
                ? comment.getMedia().getSpace().getId()
                : comment.getMemory().getSpace().getId();

        SpaceMember membership = spaceAccessService.requireMember(spaceId, currentUserId);
        if (!comment.getUser().getId().equals(currentUserId) && membership.getRole() != SpaceRole.OWNER) {
            throw new ForbiddenException("Only the comment author or space owner can delete this comment");
        }
        commentRepository.delete(comment);
    }

    private User getCurrentUser() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        return userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

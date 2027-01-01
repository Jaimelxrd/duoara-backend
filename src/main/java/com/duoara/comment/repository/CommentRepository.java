package com.duoara.comment.repository;

import com.duoara.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    @Query("SELECT c FROM Comment c JOIN FETCH c.user LEFT JOIN FETCH c.media m LEFT JOIN FETCH m.space LEFT JOIN FETCH c.memory mem LEFT JOIN FETCH mem.space WHERE c.id = :id")
    Optional<Comment> findByIdWithContext(@Param("id") UUID id);

    @Query(
            value = "SELECT c FROM Comment c JOIN FETCH c.user WHERE c.media.id = :mediaId ORDER BY c.createdAt ASC",
            countQuery = "SELECT COUNT(c) FROM Comment c WHERE c.media.id = :mediaId"
    )
    Page<Comment> findAllByMediaId(@Param("mediaId") UUID mediaId, Pageable pageable);

    @Query(
            value = "SELECT c FROM Comment c JOIN FETCH c.user WHERE c.memory.id = :memoryId ORDER BY c.createdAt ASC",
            countQuery = "SELECT COUNT(c) FROM Comment c WHERE c.memory.id = :memoryId"
    )
    Page<Comment> findAllByMemoryId(@Param("memoryId") UUID memoryId, Pageable pageable);

    void deleteAllByMediaId(UUID mediaId);
}

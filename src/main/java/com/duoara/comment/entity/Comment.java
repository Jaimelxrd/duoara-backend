package com.duoara.comment.entity;

import com.duoara.media.entity.Media;
import com.duoara.memory.entity.Memory;
import com.duoara.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "media_id")
    private Media media;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memory_id")
    private Memory memory;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Comment() {
    }

    public static Comment forMedia(User user, Media media, String content) {
        Comment comment = new Comment();
        comment.user = user;
        comment.media = media;
        comment.content = content;
        return comment;
    }

    public static Comment forMemory(User user, Memory memory, String content) {
        Comment comment = new Comment();
        comment.user = user;
        comment.memory = memory;
        comment.content = content;
        return comment;
    }

    @PrePersist
    void onCreate() {
        if ((media == null && memory == null) || (media != null && memory != null)) {
            throw new IllegalStateException("Comment must reference either a media item or a memory, never both.");
        }
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public Media getMedia() { return media; }
    public Memory getMemory() { return memory; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}

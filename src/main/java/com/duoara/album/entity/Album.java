package com.duoara.album.entity;

import com.duoara.media.entity.Media;
import com.duoara.space.entity.Space;
import com.duoara.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "albums")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "space_id", nullable = false)
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cover_media_id")
    private Media coverMedia;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Album() {
    }

    public Album(Space space, User createdBy, String title, String description, Media coverMedia) {
        this.space = space;
        this.createdBy = createdBy;
        this.title = title;
        this.description = description;
        this.coverMedia = coverMedia;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Space getSpace() { return space; }
    public User getCreatedBy() { return createdBy; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Media getCoverMedia() { return coverMedia; }
    public void setCoverMedia(Media coverMedia) { this.coverMedia = coverMedia; }
    public Instant getCreatedAt() { return createdAt; }
}

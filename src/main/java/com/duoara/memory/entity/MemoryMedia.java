package com.duoara.memory.entity;

import com.duoara.media.entity.Media;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "memory_media",
        uniqueConstraints = @UniqueConstraint(name = "uk_memory_media_memory_media", columnNames = {"memory_id", "media_id"})
)
public class MemoryMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "memory_id", nullable = false)
    private Memory memory;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    protected MemoryMedia() {
    }

    public MemoryMedia(Memory memory, Media media) {
        this.memory = memory;
        this.media = media;
    }

    @PrePersist
    void onCreate() {
        this.addedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Memory getMemory() { return memory; }
    public Media getMedia() { return media; }
    public Instant getAddedAt() { return addedAt; }
}

package com.duoara.capsule.entity;

import com.duoara.media.entity.Media;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "capsule_media",
        uniqueConstraints = @UniqueConstraint(name = "uk_capsule_media_capsule_media", columnNames = {"capsule_id", "media_id"})
)
public class CapsuleMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "capsule_id", nullable = false)
    private TimeCapsule capsule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    protected CapsuleMedia() {
    }

    public CapsuleMedia(TimeCapsule capsule, Media media) {
        this.capsule = capsule;
        this.media = media;
    }

    public UUID getId() { return id; }
    public TimeCapsule getCapsule() { return capsule; }
    public Media getMedia() { return media; }
}

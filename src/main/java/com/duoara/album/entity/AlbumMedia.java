package com.duoara.album.entity;

import com.duoara.media.entity.Media;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "album_media",
        uniqueConstraints = @UniqueConstraint(name = "uk_album_media_album_media", columnNames = {"album_id", "media_id"})
)
public class AlbumMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    protected AlbumMedia() {
    }

    public AlbumMedia(Album album, Media media) {
        this.album = album;
        this.media = media;
    }

    @PrePersist
    void onCreate() {
        this.addedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Album getAlbum() { return album; }
    public Media getMedia() { return media; }
    public Instant getAddedAt() { return addedAt; }
}

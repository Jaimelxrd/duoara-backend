package com.duoara.album.repository;

import com.duoara.album.entity.AlbumMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlbumMediaRepository extends JpaRepository<AlbumMedia, UUID> {
    boolean existsByAlbumIdAndMediaId(UUID albumId, UUID mediaId);
    Optional<AlbumMedia> findByAlbumIdAndMediaId(UUID albumId, UUID mediaId);

    @Query("SELECT am FROM AlbumMedia am JOIN FETCH am.media m JOIN FETCH m.uploadedBy WHERE am.album.id = :albumId ORDER BY am.addedAt DESC")
    List<AlbumMedia> findAllByAlbumIdWithMedia(@Param("albumId") UUID albumId);

    void deleteAllByMediaId(UUID mediaId);
}

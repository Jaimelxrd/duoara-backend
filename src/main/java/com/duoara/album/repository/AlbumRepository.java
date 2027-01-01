package com.duoara.album.repository;

import com.duoara.album.entity.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AlbumRepository extends JpaRepository<Album, UUID> {
    Page<Album> findAllBySpaceIdOrderByCreatedAtDesc(UUID spaceId, Pageable pageable);

    @Query("SELECT a FROM Album a JOIN FETCH a.space JOIN FETCH a.createdBy LEFT JOIN FETCH a.coverMedia WHERE a.id = :id")
    Optional<Album> findByIdWithDetails(@Param("id") UUID id);

    @Modifying
    @Query("UPDATE Album a SET a.coverMedia = NULL WHERE a.coverMedia.id = :mediaId")
    void clearCoverMedia(@Param("mediaId") UUID mediaId);
}

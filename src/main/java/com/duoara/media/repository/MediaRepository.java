package com.duoara.media.repository;

import com.duoara.media.entity.Media;
import com.duoara.media.entity.MediaStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MediaRepository extends JpaRepository<Media, UUID> {

    @Query("SELECT m FROM Media m JOIN FETCH m.space JOIN FETCH m.uploadedBy WHERE m.id = :id")
    Optional<Media> findByIdWithDetails(@Param("id") UUID id);

    @Query("""
            SELECT m FROM Media m
            WHERE m.space.id = :spaceId
              AND m.status = :status
              AND (:mimePrefix IS NULL OR LOWER(m.mimeType) LIKE LOWER(CONCAT(:mimePrefix, '%')))
              AND (:search IS NULL OR LOWER(m.originalName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(m.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Media> findBySpaceAndFilters(
            @Param("spaceId") UUID spaceId,
            @Param("status") MediaStatus status,
            @Param("mimePrefix") String mimePrefix,
            @Param("search") String search,
            Pageable pageable
    );
}

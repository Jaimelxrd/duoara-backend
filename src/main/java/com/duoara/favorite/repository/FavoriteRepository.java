package com.duoara.favorite.repository;

import com.duoara.favorite.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {
    boolean existsByUserIdAndMediaId(UUID userId, UUID mediaId);
    Optional<Favorite> findByUserIdAndMediaId(UUID userId, UUID mediaId);

    @Query(
            value = "SELECT f FROM Favorite f JOIN FETCH f.media m JOIN FETCH m.uploadedBy WHERE f.user.id = :userId AND m.space.id = :spaceId ORDER BY f.createdAt DESC",
            countQuery = "SELECT COUNT(f) FROM Favorite f WHERE f.user.id = :userId AND f.media.space.id = :spaceId"
    )
    Page<Favorite> findAllByUserIdAndSpaceId(@Param("userId") UUID userId, @Param("spaceId") UUID spaceId, Pageable pageable);

    void deleteAllByMediaId(UUID mediaId);
}

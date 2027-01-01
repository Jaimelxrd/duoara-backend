package com.duoara.memory.repository;

import com.duoara.memory.entity.MemoryMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemoryMediaRepository extends JpaRepository<MemoryMedia, UUID> {
    boolean existsByMemoryIdAndMediaId(UUID memoryId, UUID mediaId);
    Optional<MemoryMedia> findByMemoryIdAndMediaId(UUID memoryId, UUID mediaId);

    @Query("SELECT mm FROM MemoryMedia mm JOIN FETCH mm.media m JOIN FETCH m.uploadedBy WHERE mm.memory.id = :memoryId ORDER BY mm.addedAt ASC")
    List<MemoryMedia> findAllByMemoryIdWithMedia(@Param("memoryId") UUID memoryId);

    void deleteAllByMediaId(UUID mediaId);
}

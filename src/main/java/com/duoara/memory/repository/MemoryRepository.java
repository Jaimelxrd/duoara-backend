package com.duoara.memory.repository;

import com.duoara.memory.entity.Memory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MemoryRepository extends JpaRepository<Memory, UUID> {
    Page<Memory> findAllBySpaceIdOrderByEventDateDescCreatedAtDesc(UUID spaceId, Pageable pageable);

    @Query("SELECT m FROM Memory m JOIN FETCH m.space JOIN FETCH m.createdBy WHERE m.id = :id")
    Optional<Memory> findByIdWithDetails(@Param("id") UUID id);
}

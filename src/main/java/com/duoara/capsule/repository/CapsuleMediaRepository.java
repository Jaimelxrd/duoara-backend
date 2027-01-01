package com.duoara.capsule.repository;

import com.duoara.capsule.entity.CapsuleMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CapsuleMediaRepository extends JpaRepository<CapsuleMedia, UUID> {
    void deleteAllByMediaId(UUID mediaId);
}

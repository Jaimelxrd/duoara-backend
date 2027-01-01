package com.duoara.capsule.repository;

import com.duoara.capsule.entity.TimeCapsule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TimeCapsuleRepository extends JpaRepository<TimeCapsule, UUID> {
    List<TimeCapsule> findAllBySpaceIdOrderByUnlockAtAsc(UUID spaceId);
}

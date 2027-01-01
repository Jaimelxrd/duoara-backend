package com.duoara.space.repository;

import com.duoara.space.entity.SpaceMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpaceMemberRepository extends JpaRepository<SpaceMember, UUID> {
    boolean existsBySpaceIdAndUserId(UUID spaceId, UUID userId);
    Optional<SpaceMember> findBySpaceIdAndUserId(UUID spaceId, UUID userId);

    @Query("SELECT sm FROM SpaceMember sm JOIN FETCH sm.user WHERE sm.space.id = :spaceId ORDER BY sm.joinedAt ASC")
    List<SpaceMember> findAllBySpaceIdWithUser(@Param("spaceId") UUID spaceId);
}

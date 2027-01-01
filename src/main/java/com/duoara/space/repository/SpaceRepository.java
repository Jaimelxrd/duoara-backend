package com.duoara.space.repository;

import com.duoara.space.entity.Space;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SpaceRepository extends JpaRepository<Space, UUID> {

    @Query("SELECT sm.space FROM SpaceMember sm WHERE sm.user.id = :userId ORDER BY sm.space.createdAt DESC")
    List<Space> findAllByMemberUserId(@Param("userId") UUID userId);
}

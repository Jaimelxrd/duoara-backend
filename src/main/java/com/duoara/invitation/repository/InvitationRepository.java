package com.duoara.invitation.repository;

import com.duoara.invitation.entity.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    @Query("SELECT i FROM Invitation i JOIN FETCH i.space WHERE i.tokenHash = :tokenHash")
    Optional<Invitation> findByTokenHashWithSpace(@Param("tokenHash") String tokenHash);
}

package com.duoara.space.entity;

import com.duoara.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "space_members",
        uniqueConstraints = @UniqueConstraint(name = "uk_space_members_space_user", columnNames = {"space_id", "user_id"})
)
public class SpaceMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "space_id", nullable = false)
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SpaceRole role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected SpaceMember() {
    }

    public SpaceMember(Space space, User user, SpaceRole role) {
        this.space = space;
        this.user = user;
        this.role = role;
    }

    @PrePersist
    void onCreate() {
        this.joinedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Space getSpace() { return space; }
    public User getUser() { return user; }
    public SpaceRole getRole() { return role; }
    public void setRole(SpaceRole role) { this.role = role; }
    public Instant getJoinedAt() { return joinedAt; }
}

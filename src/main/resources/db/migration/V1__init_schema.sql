-- DUOARA Database Schema (v1)
-- Compatible with PostgreSQL 15+

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    name            VARCHAR(150) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    profile_picture VARCHAR(1024),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY,
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expires_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);

CREATE TABLE password_reset_tokens (
    id          UUID PRIMARY KEY,
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expires_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    used        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_password_reset_tokens_user_id ON password_reset_tokens(user_id);

CREATE TABLE spaces (
    id          UUID PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    owner_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_spaces_owner_id ON spaces(owner_id);

CREATE TABLE space_members (
    id          UUID PRIMARY KEY,
    space_id    UUID NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role        VARCHAR(20) NOT NULL CHECK (role IN ('OWNER', 'MEMBER')),
    joined_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_space_members_space_user UNIQUE (space_id, user_id)
);

CREATE INDEX idx_space_members_user_id ON space_members(user_id);
CREATE INDEX idx_space_members_space_id ON space_members(space_id);

CREATE TABLE invitations (
    id              UUID PRIMARY KEY,
    space_id        UUID NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    invited_email   VARCHAR(255) NOT NULL,
    token_hash      VARCHAR(64) NOT NULL UNIQUE,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'EXPIRED')),
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_invitations_space_id ON invitations(space_id);
CREATE INDEX idx_invitations_invited_email ON invitations(invited_email);

CREATE TABLE media (
    id              UUID PRIMARY KEY,
    space_id        UUID NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    uploaded_by     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    original_name   VARCHAR(500) NOT NULL,
    storage_key     VARCHAR(1024) NOT NULL UNIQUE,
    mime_type       VARCHAR(150) NOT NULL,
    file_size       BIGINT NOT NULL CHECK (file_size >= 0),
    description     TEXT,
    captured_at     TIMESTAMP WITH TIME ZONE,
    status          VARCHAR(20) NOT NULL DEFAULT 'READY' CHECK (status IN ('PENDING', 'READY')),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_media_space_id ON media(space_id);
CREATE INDEX idx_media_uploaded_by ON media(uploaded_by);
CREATE INDEX idx_media_space_status_created ON media(space_id, status, created_at DESC);

CREATE TABLE albums (
    id              UUID PRIMARY KEY,
    space_id        UUID NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    created_by      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    cover_media_id  UUID REFERENCES media(id) ON DELETE SET NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_albums_space_id ON albums(space_id);

CREATE TABLE album_media (
    id          UUID PRIMARY KEY,
    album_id    UUID NOT NULL REFERENCES albums(id) ON DELETE CASCADE,
    media_id    UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    added_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_album_media_album_media UNIQUE (album_id, media_id)
);

CREATE INDEX idx_album_media_album_id ON album_media(album_id);
CREATE INDEX idx_album_media_media_id ON album_media(media_id);

CREATE TABLE memories (
    id              UUID PRIMARY KEY,
    space_id        UUID NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    created_by      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    event_date      DATE NOT NULL,
    location_name   VARCHAR(255),
    latitude        NUMERIC(10, 7),
    longitude       NUMERIC(10, 7),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_memories_space_id ON memories(space_id);
CREATE INDEX idx_memories_space_event_date ON memories(space_id, event_date DESC);

CREATE TABLE memory_media (
    id          UUID PRIMARY KEY,
    memory_id   UUID NOT NULL REFERENCES memories(id) ON DELETE CASCADE,
    media_id    UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    added_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_memory_media_memory_media UNIQUE (memory_id, media_id)
);

CREATE INDEX idx_memory_media_memory_id ON memory_media(memory_id);
CREATE INDEX idx_memory_media_media_id ON memory_media(media_id);

CREATE TABLE comments (
    id          UUID PRIMARY KEY,
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    media_id    UUID REFERENCES media(id) ON DELETE CASCADE,
    memory_id   UUID REFERENCES memories(id) ON DELETE CASCADE,
    content     TEXT NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_comments_target_exclusive CHECK (
        (media_id IS NOT NULL AND memory_id IS NULL) OR
        (media_id IS NULL AND memory_id IS NOT NULL)
    )
);

CREATE INDEX idx_comments_media_id ON comments(media_id);
CREATE INDEX idx_comments_memory_id ON comments(memory_id);

CREATE TABLE favorites (
    id          UUID PRIMARY KEY,
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    media_id    UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_favorites_user_media UNIQUE (user_id, media_id)
);

CREATE INDEX idx_favorites_user_id ON favorites(user_id);
CREATE INDEX idx_favorites_media_id ON favorites(media_id);

CREATE TABLE time_capsules (
    id          UUID PRIMARY KEY,
    space_id    UUID NOT NULL REFERENCES spaces(id) ON DELETE CASCADE,
    created_by  UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    message     TEXT,
    unlock_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    status      VARCHAR(20) NOT NULL CHECK (status IN ('LOCKED', 'UNLOCKED')),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_time_capsules_space_id ON time_capsules(space_id);

CREATE TABLE capsule_media (
    id          UUID PRIMARY KEY,
    capsule_id  UUID NOT NULL REFERENCES time_capsules(id) ON DELETE CASCADE,
    media_id    UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    CONSTRAINT uk_capsule_media_capsule_media UNIQUE (capsule_id, media_id)
);

CREATE INDEX idx_capsule_media_capsule_id ON capsule_media(capsule_id);

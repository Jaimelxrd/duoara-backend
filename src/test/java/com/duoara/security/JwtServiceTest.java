package com.duoara.security;

import com.duoara.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("unit-test-jwt-secret-key-with-more-than-32-bytes!");
        properties.setAccessExpirationMs(60_000L);
        properties.setRefreshExpirationMs(300_000L);
        jwtService = new JwtService(properties);
    }

    @Test
    void shouldGenerateAndValidateAccessToken() {
        User user = new User("Alice", "alice@duoara.com", "hashed");
        UUID userId = UUID.randomUUID();
        ReflectionTestUtils.setField(user, "id", userId);

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractUserId(token)).isEqualTo(userId);
    }

    @Test
    void shouldRejectTamperedToken() {
        assertThat(jwtService.isTokenValid("invalid.jwt.token")).isFalse();
    }
}

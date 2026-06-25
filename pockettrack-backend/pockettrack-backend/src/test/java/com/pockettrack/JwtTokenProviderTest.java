package com.pockettrack.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.assertj.core.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    // A valid Base64-encoded 256-bit key for testing
    private static final String TEST_SECRET =
            "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final long   EXPIRY_MS   = 3_600_000L; // 1 hour

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret",    TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", EXPIRY_MS);
    }

    private UserDetails user(String email) {
        return new User(email, "", Collections.emptyList());
    }

    @Test
    @DisplayName("generateToken: produces a non-blank token")
    void generateToken_notBlank() {
        String token = jwtTokenProvider.generateToken(user("alice@example.com"));
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("extractEmail: recovers the subject from the token")
    void extractEmail_roundTrip() {
        String token = jwtTokenProvider.generateToken(user("alice@example.com"));
        assertThat(jwtTokenProvider.extractEmail(token)).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("validateToken: valid token for correct user → true")
    void validateToken_valid() {
        UserDetails ud    = user("alice@example.com");
        String      token = jwtTokenProvider.generateToken(ud);
        assertThat(jwtTokenProvider.validateToken(token, ud)).isTrue();
    }

    @Test
    @DisplayName("validateToken: token for different user → false")
    void validateToken_wrongUser() {
        String      token = jwtTokenProvider.generateToken(user("alice@example.com"));
        UserDetails other = user("bob@example.com");
        assertThat(jwtTokenProvider.validateToken(token, other)).isFalse();
    }

    @Test
    @DisplayName("validateToken: tampered token → false")
    void validateToken_tampered() {
        String token = jwtTokenProvider.generateToken(user("alice@example.com"));
        String bad   = token.substring(0, token.length() - 4) + "XXXX";
        assertThat(jwtTokenProvider.validateToken(bad, user("alice@example.com"))).isFalse();
    }
}

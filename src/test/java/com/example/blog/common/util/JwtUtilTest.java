package com.example.blog.common.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-which-is-at-least-256-bits-long-for-hs512");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtUtil.generateToken(1L, "testuser", "ADMIN");
        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3);

        assertTrue(jwtUtil.validateToken(token));
        assertEquals("testuser", jwtUtil.getUsernameFromToken(token));
        assertEquals(Long.valueOf(1L), jwtUtil.getUserIdFromToken(token));
        assertEquals("ADMIN", jwtUtil.getRoleFromToken(token));
    }

    @Test
    void rejectInvalidToken() {
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
        assertFalse(jwtUtil.validateToken(""));
        assertFalse(jwtUtil.validateToken(null));
    }

    @Test
    void rejectTamperedToken() {
        String token = jwtUtil.generateToken(1L, "user", "USER");
        String tampered = token.substring(0, token.lastIndexOf('.')) + ".tampered_signature";
        assertFalse(jwtUtil.validateToken(tampered));
    }

    @Test
    void extractClaimsFromToken() {
        String token = jwtUtil.generateToken(42L, "admin", "ADMIN");
        assertEquals("admin", jwtUtil.getUsernameFromToken(token));
        assertEquals(Long.valueOf(42L), jwtUtil.getUserIdFromToken(token));
        assertEquals("ADMIN", jwtUtil.getRoleFromToken(token));
    }
}

package com.himanshu.ecommerce.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService service = new JwtService(
            "test-secret-key-that-is-at-least-32-bytes-long", 60);

    @Test
    void generatesAndValidatesToken() {
        String token = service.generateToken("user@example.com");
        assertTrue(service.isValid(token));
        assertEquals("user@example.com", service.extractSubject(token));
    }

    @Test
    void rejectsGarbageToken() {
        assertFalse(service.isValid("not-a-token"));
    }
}
package com.alicorp.wms.security;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilsTest {

    @Test
    public void testJwtGenerationAndValidation() {
        JwtUtils jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "privateKeyResource", new FileSystemResource("src/main/resources/private.pem"));
        ReflectionTestUtils.setField(jwtUtils, "publicKeyResource", new FileSystemResource("src/main/resources/public.pem"));
        ReflectionTestUtils.setField(jwtUtils, "jwtExpiration", 3600000L);

        jwtUtils.init();

        UserDetails userDetails = new User("admin_test", "password", Collections.emptyList());
        String token = jwtUtils.generateToken(Collections.singletonMap("rol", "Administrador"), userDetails);

        assertNotNull(token);
        assertEquals("admin_test", jwtUtils.extractUsername(token));
        assertTrue(jwtUtils.isTokenValid(token, userDetails));

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("password123");
        System.out.println("BCrypt hash for password123: " + hash);
        assertTrue(encoder.matches("password123", hash));
    }
}

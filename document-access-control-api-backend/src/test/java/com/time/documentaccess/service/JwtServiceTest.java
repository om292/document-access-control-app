package com.time.documentaccess.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.time.documentaccess.model.AppUser;
import com.time.documentaccess.model.Role;
import com.time.documentaccess.security.JwtService;

class JwtServiceTest {
    private static final String TEST_SECRET = "ZHVtbXktdGVzdC1zZWNyZXQtdGhhdC1pcy1hdC1sZWFzdC0zMi1ieXRlcw==";

    @Test void generatedTokenContainsUserIdentityAndExpires() {
        JwtService service = new JwtService(TEST_SECRET, 60_000);
        AppUser user = new AppUser();
        user.setEmail("user@example.com");
        user.setRole(Role.USER);
        var claims = service.parse(service.generate(user));
        assertEquals("user@example.com", claims.getSubject());
        assertNotNull(claims.getId());
        assertNotNull(claims.getExpiration());
    }
}

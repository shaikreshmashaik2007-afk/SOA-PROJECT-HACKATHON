package com.edupulse.gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtGatewayFilterTest {
    private static final String SECRET = "EduPulseTestSecretForSigningTokens123456";
    private final JwtGatewayFilter filter = new JwtGatewayFilter(SECRET);

    @Test
    void rejectsMissingToken() throws Exception {
        MockHttpServletResponse response = filter("GET", null);
        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Missing or invalid JWT token"));
    }

    @Test
    void rejectsMalformedToken() throws Exception {
        MockHttpServletResponse response = filter("GET", "Bearer not-a-jwt");
        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Invalid or expired JWT token"));
    }

    @Test
    void leavesHealthCheckPublic() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/actuator/health");
        assertTrue(filter.shouldNotFilter(request));
    }

    @Test
    void allowsReadWithValidUserTokenButForbidsWrite() throws Exception {
        String token = token(List.of("USER"), new Date(System.currentTimeMillis() + 60_000));
        assertEquals(200, filter("GET", "Bearer " + token).getStatus());
        assertEquals(403, filter("POST", "Bearer " + token).getStatus());
    }

    @Test
    void permitsWriteWithAdminTokenAndRejectsExpiredToken() throws Exception {
        String valid = token(List.of("ADMIN"), new Date(System.currentTimeMillis() + 60_000));
        String expired = token(List.of("ADMIN"), new Date(System.currentTimeMillis() - 60_000));
        assertEquals(200, filter("DELETE", "Bearer " + valid).getStatus());
        assertEquals(401, filter("GET", "Bearer " + expired).getStatus());
    }

    private MockHttpServletResponse filter(String method, String authorization) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/students/1");
        request.setMethod(method);
        if (authorization != null) request.addHeader("Authorization", authorization);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {};
        filter.doFilterInternal(request, response, chain);
        return response;
    }

    private String token(List<String> roles, Date expiration) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder().subject("test-user").claim("roles", roles)
                .issuedAt(new Date()).expiration(expiration).signWith(key).compact();
    }
}

package com.attendence.attendence_microservice.UnitTest.JwtUtil;

import com.attendence.attendence_microservice.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private JwtUtil jwtUtil;
    private String secretKey = "test-secret-key-for-integration-tests-must-be-at-least-256-bits-long";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", secretKey);
    }

    @Test
    void extractTokenFromHeader_whenValidBearerToken_thenShouldReturnToken() {
        String authHeader = "Bearer test-token-123";
        String result = jwtUtil.extractTokenFromHeader(authHeader);
        assertEquals("test-token-123", result);
    }

    @Test
    void extractTokenFromHeader_whenNoBearerPrefix_thenShouldReturnNull() {
        String authHeader = "test-token-123";
        String result = jwtUtil.extractTokenFromHeader(authHeader);
        assertNull(result);
    }

    @Test
    void extractTokenFromHeader_whenNull_thenShouldReturnNull() {
        String result = jwtUtil.extractTokenFromHeader(null);
        assertNull(result);
    }

    @Test
    void extractTokenFromHeader_whenEmptyString_thenShouldReturnNull() {
        String result = jwtUtil.extractTokenFromHeader("");
        assertNull(result);
    }

    @Test
    void extractPrincipalId_whenTokenHasPrincipalIdClaim_thenShouldReturnUUID() {
        UUID expectedId = UUID.randomUUID();
        String token = createTokenWithPrincipalId(expectedId);

        UUID result = jwtUtil.extractPrincipalId(token);

        assertNotNull(result);
        assertEquals(expectedId, result);
    }

    @Test
    void extractPrincipalId_whenTokenHasSubject_thenShouldReturnUUID() {
        UUID expectedId = UUID.randomUUID();
        String token = createTokenWithSubject(expectedId.toString());

        UUID result = jwtUtil.extractPrincipalId(token);

        assertNotNull(result);
        assertEquals(expectedId, result);
    }

    @Test
    void extractPrincipalId_whenTokenHasNoPrincipalIdOrSubject_thenShouldThrowException() {
        String token = createTokenWithoutPrincipalId();

        assertThrows(IllegalArgumentException.class, () -> {
            jwtUtil.extractPrincipalId(token);
        });
    }

    @Test
    void validateToken_whenTokenIsValid_thenShouldReturnTrue() {
        UUID principalId = UUID.randomUUID();
        Date expiration = new Date(System.currentTimeMillis() + 3600000);
        String token = createTokenWithPrincipalIdAndExpiration(principalId, expiration);

        boolean result = jwtUtil.validateToken(token);

        assertTrue(result);
    }

    @Test
    void validateToken_whenTokenIsExpired_thenShouldReturnFalse() {
        UUID principalId = UUID.randomUUID();
        Date expiration = new Date(System.currentTimeMillis() - 3600000);
        String token = createTokenWithPrincipalIdAndExpiration(principalId, expiration);

        boolean result = jwtUtil.validateToken(token);

        assertFalse(result);
    }

    @Test
    void validateToken_whenTokenIsInvalid_thenShouldReturnFalse() {
        String invalidToken = "invalid.token.here";

        boolean result = jwtUtil.validateToken(invalidToken);

        assertFalse(result);
    }

    @Test
    void validateToken_whenTokenIsNull_thenShouldReturnFalse() {
        boolean result = jwtUtil.validateToken(null);

        assertFalse(result);
    }

    private String createTokenWithPrincipalId(UUID principalId) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claim("principalId", principalId.toString())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    private String createTokenWithSubject(String subject) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(subject)
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    private String createTokenWithoutPrincipalId() {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claim("otherClaim", "value")
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    private String createTokenWithPrincipalIdAndExpiration(UUID principalId, Date expiration) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .claim("principalId", principalId.toString())
                .expiration(expiration)
                .signWith(key)
                .compact();
    }
}




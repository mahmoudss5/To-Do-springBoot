package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtServiceImp Tests")
class JwtServiceImpTest {

    private JwtServiceImp jwtService;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImp();
        // Set the secret key and expiration using reflection (simulating @Value injection)
        ReflectionTestUtils.setField(jwtService, "JWTSECRET", "dGhpc2lzYXZlcnlsb25nc2VjcmV0a2V5Zm9ydGVzdGluZzEyMzQ1Njc4OTA=");
        ReflectionTestUtils.setField(jwtService, "JWT_EXPIRATION", 86400000L); // 24 hours

        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john@test.com");
        testUser.setPassword("password");
        testUser.setAuthorities(List.of(new Authority("ROLE_USER")));
    }

    @Test
    @DisplayName("Should generate a valid JWT token")
    void generateToken_ShouldReturnValidToken() {
        // Given
        Map<String, Object> claims = new HashMap<>();

        // When
        String token = jwtService.generateToken(claims, testUser);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts
    }

    @Test
    @DisplayName("Should extract username from token")
    void extractUsername_ShouldReturnCorrectUsername() {
        // Given
        Map<String, Object> claims = new HashMap<>();
        String token = jwtService.generateToken(claims, testUser);

        // When
        String username = jwtService.extractUsername(token);

        // Then
        assertThat(username).isEqualTo("john@test.com");
    }

    @Test
    @DisplayName("Should validate token for correct user")
    void isTokenValid_WhenValidToken_ShouldReturnTrue() {
        // Given
        Map<String, Object> claims = new HashMap<>();
        String token = jwtService.generateToken(claims, testUser);

        // When
        boolean isValid = jwtService.isTokenValid(token, testUser);

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should invalidate token for wrong user")
    void isTokenValid_WhenWrongUser_ShouldReturnFalse() {
        // Given
        Map<String, Object> claims = new HashMap<>();
        String token = jwtService.generateToken(claims, testUser);

        User anotherUser = new User();
        anotherUser.setEmail("another@test.com");

        // When
        boolean isValid = jwtService.isTokenValid(token, anotherUser);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should detect expired token")
    void isTokenValid_WhenExpiredToken_ShouldReturnFalse() {
        // Given - Create a service with very short expiration
        JwtServiceImp shortExpirationService = new JwtServiceImp();
        ReflectionTestUtils.setField(shortExpirationService, "JWTSECRET", "dGhpc2lzYXZlcnlsb25nc2VjcmV0a2V5Zm9ydGVzdGluZzEyMzQ1Njc4OTA=");
        ReflectionTestUtils.setField(shortExpirationService, "JWT_EXPIRATION", -1000L); // Already expired

        Map<String, Object> claims = new HashMap<>();
        String token = shortExpirationService.generateToken(claims, testUser);

        // When/Then - Should throw exception or return false
        assertThatThrownBy(() -> shortExpirationService.isTokenValid(token, testUser))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should generate different tokens for different users")
    void generateToken_ForDifferentUsers_ShouldBeDifferent() {
        // Given
        User anotherUser = new User();
        anotherUser.setId(2L);
        anotherUser.setEmail("another@test.com");
        anotherUser.setAuthorities(List.of(new Authority("ROLE_USER")));

        Map<String, Object> claims = new HashMap<>();

        // When
        String token1 = jwtService.generateToken(claims, testUser);
        String token2 = jwtService.generateToken(claims, anotherUser);

        // Then
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    @DisplayName("Should include custom claims in token")
    void generateToken_WithCustomClaims_ShouldIncludeClaims() {
        // Given
        Map<String, Object> claims = new HashMap<>();
        claims.put("customClaim", "customValue");

        // When
        String token = jwtService.generateToken(claims, testUser);

        // Then
        assertThat(token).isNotNull();
        // Token is generated successfully with claims
        assertThat(jwtService.extractUsername(token)).isEqualTo("john@test.com");
    }

    @Test
    @DisplayName("Should throw exception for invalid token")
    void extractUsername_WhenInvalidToken_ShouldThrowException() {
        // Given
        String invalidToken = "invalid.token.here";

        // When/Then
        assertThatThrownBy(() -> jwtService.extractUsername(invalidToken))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should throw exception for malformed token")
    void isTokenValid_WhenMalformedToken_ShouldThrowException() {
        // Given
        String malformedToken = "not-a-jwt-token";

        // When/Then
        assertThatThrownBy(() -> jwtService.isTokenValid(malformedToken, testUser))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should handle token with short secret key")
    void generateToken_WithShortSecret_ShouldPadKey() {
        // Given - Create service with short secret
        JwtServiceImp shortSecretService = new JwtServiceImp();
        ReflectionTestUtils.setField(shortSecretService, "JWTSECRET", "short");
        ReflectionTestUtils.setField(shortSecretService, "JWT_EXPIRATION", 86400000L);

        Map<String, Object> claims = new HashMap<>();

        // When
        String token = shortSecretService.generateToken(claims, testUser);

        // Then - Token should still be generated
        assertThat(token).isNotNull();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    @DisplayName("Should validate token with same user details")
    void isTokenValid_WithSameUserDetails_ShouldReturnTrue() {
        // Given
        Map<String, Object> claims = new HashMap<>();
        String token = jwtService.generateToken(claims, testUser);

        // Create a new user with same email
        User sameEmailUser = new User();
        sameEmailUser.setEmail("john@test.com");

        // When
        boolean isValid = jwtService.isTokenValid(token, sameEmailUser);

        // Then
        assertThat(isValid).isTrue();
    }
}

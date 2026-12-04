package com.deliverytech.delivery_api.security;

import com.deliverytech.delivery_api.model.User;
import com.deliverytech.delivery_api.enums.Role;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtUtil Tests")
class JwtUtilTest {

    // must have at least 32 bytes for HS256
    private static final String SECRET = "mySuperSecureSecretKeyForJwtTests123456";
    private static final long EXPIRATION_MS = 3_600_000L; // 1 hora

    private JwtUtil jwtUtil;
    private User user;


    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", EXPIRATION_MS);

        user = new User();
        user.setId(1L);
        user.setEmail("john@email.com");
        user.setPassword("encodedPassword");
        user.setName("John Smith");
        user.setRole(Role.CLIENT);
        user.setActive(true);
    }

    @Test
    @DisplayName("Should generate a non-null, non-empty token")
    void should_GenerateToken_When_ValidUserDetails() {
        String token = jwtUtil.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Should correctly extract the username (subject) from the token")
    void should_ExtractUsername_When_TokenIsValid() {
        String token = jwtUtil.generateToken(user);

        assertEquals("john@email.com", jwtUtil.extractUsername(token));
    }

    @Test
    @DisplayName("Should extract custom claims when the UserDetails is a User")
    void should_ExtractCustomClaims_When_UserDetailsIsUser() {
        user.setRestaurantId(10L);
        String token = jwtUtil.generateToken(user);

        assertEquals(1L, jwtUtil.extractUserId(token));
        assertEquals("CLIENT", jwtUtil.extractRole(token));
        assertEquals("John Smith", jwtUtil.extractName(token));
        assertEquals(10L, jwtUtil.extractRestaurantId(token));
    }

    @Test
    @DisplayName("Should not include restaurantId in the token when the user has none linked")
    void should_NotIncludeRestaurantId_When_UserHasNoRestaurant() {
        user.setRestaurantId(null);
        String token = jwtUtil.generateToken(user);

        assertNull(jwtUtil.extractRestaurantId(token));
    }

    @Test
    @DisplayName("Should not generate custom claims for a UserDetails that is not a User")
    void should_NotExtractCustomClaims_When_UserDetailsIsNotUser() {
        UserDetails genericUser = org.springframework.security.core.userdetails.User.withUsername("generic@email.com")
                .password("password")
                .authorities("ROLE_CLIENT")
                .build();

        String token = jwtUtil.generateToken(genericUser);

        assertEquals("generic@email.com", jwtUtil.extractUsername(token));
        assertNull(jwtUtil.extractUserId(token));
        assertNull(jwtUtil.extractRole(token));
        assertNull(jwtUtil.extractName(token));
        assertNull(jwtUtil.extractRestaurantId(token));
    }

    @Test
    @DisplayName("Should return a future expiration date for a freshly generated token")
    void should_ReturnFutureExpiration_When_TokenIsFresh() {
        String token = jwtUtil.generateToken(user);

        Date expiration = jwtUtil.extractExpiration(token);

        assertTrue(expiration.after(new Date()));
    }

    @Test
    @DisplayName("Should consider the token not expired while it is valid")
    void should_ReturnFalse_When_TokenIsNotExpired() {
        String token = jwtUtil.generateToken(user);

        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    @DisplayName("Should consider the token expired after its validity has passed")
    void should_ReturnTrue_When_TokenIsExpired() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);
        String expiredToken = jwtUtil.generateToken(user);
    
        assertTrue(jwtUtil.isTokenExpired(expiredToken));
    }

    @Test
    @DisplayName("Should validate the token when the username matches and it is not expired")
    void should_ValidateToken_When_UsernameMatchesAndNotExpired() {
        String token = jwtUtil.generateToken(user);

        assertTrue(jwtUtil.validateToken(token, user));
    }

    @Test
    @DisplayName("Should not validate the token when the username does not match the UserDetails")
    void should_NotValidateToken_When_UsernameDoesNotMatch() {
        String token = jwtUtil.generateToken(user);

        User otherUser = new User();
        otherUser.setEmail("other@email.com");

        assertFalse(jwtUtil.validateToken(token, otherUser));
    }

    @Test
    @DisplayName("Should throw an exception when extracting claims from a malformed token")
    void should_ThrowException_When_TokenIsMalformed() {
        String invalidToken = "token.invalid.here";

        assertThrows(MalformedJwtException.class, () -> jwtUtil.extractUsername(invalidToken));
    }

    @Test
    @DisplayName("Should throw an exception when extracting claims from a token signed with another key")
    void should_ThrowException_When_TokenSignedWithDifferentSecret() {
        String token = jwtUtil.generateToken(user);

        JwtUtil outroJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(outroJwtUtil, "secret", "anotherCompletelyDifferentTestSecretKey");
        ReflectionTestUtils.setField(outroJwtUtil, "expiration", EXPIRATION_MS);

        assertThrows(io.jsonwebtoken.security.SignatureException.class,
                () -> outroJwtUtil.extractUsername(token));
    }

    @Test
    @DisplayName("Should not validate the token when it is expired")
    void should_NotValidateToken_When_TokenIsExpired() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);
        String expiredToken = jwtUtil.generateToken(user);

        assertFalse(jwtUtil.validateToken(expiredToken, user));
    }
}

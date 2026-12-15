package com.campus.runner.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String SECRET = "unit-test-secret-key-for-jwt-util-0123456789-abcdef";
    private static final long EXPIRE_MILLIS = 3_600_000L;

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, EXPIRE_MILLIS);

    @Test
    void shouldGenerateAndParseTokenWithUserIdAndRole() {
        String token = jwtUtil.generateToken(2L, "USER");

        Claims claims = jwtUtil.parseToken(token);

        assertThat(token).isNotBlank();
        assertThat(claims.getSubject()).isEqualTo("2");
        assertThat(jwtUtil.getUserId(claims)).isEqualTo(2L);
        assertThat(jwtUtil.getRole(claims)).isEqualTo("USER");
        assertThat(jwtUtil.getUserIdFromToken(token)).isEqualTo(2L);
        assertThat(jwtUtil.getRoleFromToken(token)).isEqualTo("USER");
        assertThat(claims.getExpiration()).isAfter(new Date());
    }

    @Test
    void expiredTokenShouldBeRejected() {
        JwtUtil expiredJwtUtil = new JwtUtil(SECRET, -1_000L);
        String token = expiredJwtUtil.generateToken(1L, "ADMIN");

        assertThatThrownBy(() -> jwtUtil.parseToken(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tamperedTokenShouldBeRejected() {
        String token = jwtUtil.generateToken(2L, "USER");
        String[] parts = token.split("\\.");
        String payload = parts[1];
        parts[1] = payload.substring(0, payload.length() - 1)
                + (payload.endsWith("A") ? "B" : "A");
        String tampered = String.join(".", parts);

        assertThatThrownBy(() -> jwtUtil.parseToken(tampered))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tooShortSecretShouldBeRejected() {
        assertThatThrownBy(() -> new JwtUtil("too-short-secret", EXPIRE_MILLIS))
                .isInstanceOf(WeakKeyException.class);
    }
}

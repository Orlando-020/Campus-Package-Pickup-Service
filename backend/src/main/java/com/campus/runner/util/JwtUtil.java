package com.campus.runner.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责签发令牌、解析令牌以及提取 userId / role。
 *
 * <p>使用 HS256 签名；{@code jwt.expire} 单位为毫秒。
 */
@Component
public class JwtUtil {

    /**
     * 自定义 Claim：用户 ID。
     */
    public static final String CLAIM_USER_ID = "userId";

    /**
     * 自定义 Claim：用户角色。
     */
    public static final String CLAIM_ROLE = "role";

    private final SecretKey secretKey;
    private final long expire;

    public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expire}") long expire) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expire = expire;
    }

    /**
     * 为指定用户签发 JWT。
     *
     * @param userId 用户 ID，写入 subject 与 userId Claim
     * @param role   用户角色，写入 role Claim
     * @return 压缩后的 JWT 字符串
     */
    public String generateToken(Long userId, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ROLE, role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expire))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 校验签名与有效期并解析 JWT 载荷。
     *
     * @param token JWT 字符串，不带 Bearer 前缀
     * @return 令牌中的 Claims
     * @throws io.jsonwebtoken.JwtException 签名错误、格式错误或令牌过期时抛出
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从令牌中提取用户 ID。
     */
    public Long getUserIdFromToken(String token) {
        return getUserId(parseToken(token));
    }

    /**
     * 从令牌中提取用户角色。
     */
    public String getRoleFromToken(String token) {
        return getRole(parseToken(token));
    }

    /**
     * 从已解析的 Claims 中读取用户 ID。
     *
     * <p>JSON 反序列化后小整数可能是 Integer，因此统一按 Number 处理；缺失时回退读取 subject。
     */
    public Long getUserId(Claims claims) {
        Object value = claims.get(CLAIM_USER_ID);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value != null) {
            return Long.valueOf(value.toString());
        }
        String subject = claims.getSubject();
        return subject == null ? null : Long.valueOf(subject);
    }

    /**
     * 从已解析的 Claims 中读取用户角色。
     */
    public String getRole(Claims claims) {
        return claims.get(CLAIM_ROLE, String.class);
    }
}

package com.infinitevision.infinite_store.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    private static final String SECRET_KEY =
            "uH9vJx8XH3QpLe2I1Q9Yw7LmNc8Tf4QsZpR+8r5b0Ks=";

    private static final long ACCESS_TOKEN_EXPIRATION =
            1000L * 60 * 60 * 24; // 24 hours

    private static final long TEMP_TOKEN_EXPIRATION =
            1000L * 60 * 15; // 15 minutes

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET_KEY));
    }

    /* ================= TOKEN GENERATION ================= */

    // TEMP token → OTP verified but username not created
    public String generateTempToken(String phoneNumber) {

        return Jwts.builder()
                .setSubject(phoneNumber)
                .claim("type", "TEMP")
                .setIssuer("InfiniteStore")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + TEMP_TOKEN_EXPIRATION))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ACCESS token → fully verified user
    public String generateToken(Long userId, String phoneNumber) {

        return Jwts.builder()
                .setSubject(phoneNumber)
                .claim("userId", userId)
                .claim("type", "ACCESS")
                .setIssuer("InfiniteStore")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_EXPIRATION))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /* ================= TOKEN EXTRACTION ================= */

    /**
     * Used by:
     * - create username (TEMP allowed)
     * - verify token API
     */
    public String extractPhoneAllowTemp(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * Used by:
     * - address
     * - cart
     * - order
     * - all secured APIs
     *
     * TEMP token ❌ NOT allowed here
     */
    public Long extractUserId(String token) {

        Claims claims = parseToken(token);

        String type = claims.get("type", String.class);

        if (!"ACCESS".equals(type)) {
            throw new RuntimeException("Temporary token not allowed for this API");
        }

        Long userId = claims.get("userId", Long.class);
        if (userId == null) {
            throw new RuntimeException("Invalid access token");
        }

        return userId;
    }

    /**
     * Used ONLY during OTP verification
     */
    public String extractPhoneFromTempToken(String token) {

        Claims claims = parseToken(token);

        if (!"TEMP".equals(claims.get("type", String.class))) {
            throw new RuntimeException("Invalid temporary token");
        }

        return claims.getSubject();
    }

    public LocalDateTime extractIssuedAt(String token) {

        return parseToken(token)
                .getIssuedAt()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    public boolean isTokenValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /* ================= COMMON ================= */

    private Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSignKey())
                    .setAllowedClockSkewSeconds(60)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new RuntimeException("JWT expired");
        } catch (JwtException e) {
            throw new RuntimeException("Invalid token");
        }
    }
    public String extractPhoneNumber(String token) {
        return parseToken(token).getSubject();
    }

}

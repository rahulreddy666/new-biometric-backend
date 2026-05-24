package com.example.biometricbackend.biometric.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * ═══════════════════════════════════════════════════════════
 * JwtUtil.java
 * Generates and validates JWT tokens for biometric sessions.
 *
 * Token contains:
 *   - employeeId
 *   - credentialId
 *   - loginType (FACE / IRIS)
 *   - role
 *   - name
 *   - issuedAt + expiration (8 hours)
 *
 * Add to pom.xml:
 *   <dependency>
 *     <groupId>io.jsonwebtoken</groupId>
 *     <artifactId>jjwt-api</artifactId>
 *     <version>0.11.5</version>
 *   </dependency>
 *   <dependency>
 *     <groupId>io.jsonwebtoken</groupId>
 *     <artifactId>jjwt-impl</artifactId>
 *     <version>0.11.5</version>
 *     <scope>runtime</scope>
 *   </dependency>
 *   <dependency>
 *     <groupId>io.jsonwebtoken</groupId>
 *     <artifactId>jjwt-jackson</artifactId>
 *     <version>0.11.5</version>
 *     <scope>runtime</scope>
 *   </dependency>
 * ═══════════════════════════════════════════════════════════
 */
@Component
public class JwtUtil {

    // ── Secret key — in production, load from application.properties ──────────
    // jwt.secret=your-256-bit-secret-here
    private static final String SECRET =
        "biometric-attendance-secret-key-256-bits-long!!";

    private static final long EXPIRATION_MS = 8 * 60 * 60 * 1000L; // 8 hours

    private Key getSigningKey() {
        byte[] keyBytes = SECRET.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // ─────────────────────────────────────────────────────────────
    // Generate JWT token
    // ─────────────────────────────────────────────────────────────
    public String generateToken(String employeeId, Long credentialId,
                                 String loginType, String role, String name) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("credentialId", credentialId);
        claims.put("loginType",    loginType);
        claims.put("role",         role != null ? role : "EMPLOYEE");
        claims.put("name",         name != null ? name : employeeId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(employeeId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ─────────────────────────────────────────────────────────────
    // Validate token and return claims
    // ─────────────────────────────────────────────────────────────
    public Claims validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ─────────────────────────────────────────────────────────────
    // Extract employeeId from token
    // ─────────────────────────────────────────────────────────────
    public String getEmployeeId(String token) {
        return validateToken(token).getSubject();
    }

    // ─────────────────────────────────────────────────────────────
    // Check if token is expired
    // ─────────────────────────────────────────────────────────────
    public boolean isTokenValid(String token) {
        try {
            Claims claims = validateToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
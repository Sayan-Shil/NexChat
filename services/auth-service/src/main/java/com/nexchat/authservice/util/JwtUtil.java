package com.nexchat.authservice.util;

import com.nexchat.authservice.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private final SecretKey signingKey;
    private final long expiration;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration) {
        this.signingKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    // Jwt Creation

    public String generateToken(User user){

        // Claims Creation
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());
        claims.put("roles", user.getRole().name());
        claims.put("name", user.getDisplayName());
        claims.put("pic", user.getProfileImageUrl());

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .signWith(signingKey)  // This is signing key
                .subject(String.valueOf(user.getId()))
                .claims(claims)
                .issuedAt(new Date(now))
                .expiration(new Date(now+expiration))
                .compact();
    }


    // Jwt Validation

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(signingKey) // Verifying Token with key
                    .build()
                    .parseSignedClaims(token); // No problem is fetching claims, so valid
            return true;
        } catch (ExpiredJwtException e) {
            // Token was valid but has expired
            // Client needs to refresh their token
            System.out.println("JWT expired: " + e.getMessage());

        } catch (SignatureException e) {
            // Token signature doesn't match our secret key
            // Could be tampered or wrong secret
            System.out.println("Invalid JWT signature: " + e.getMessage());

        } catch (MalformedJwtException e) {
            // Token is not a valid JWT format
            // Not 3 parts separated by dots
            System.out.println("Malformed JWT: " + e.getMessage());

        } catch (UnsupportedJwtException e) {
            // Token uses algorithm we don't support
            System.out.println("Unsupported JWT: " + e.getMessage());

        } catch (IllegalArgumentException e) {
            // Token string is null or empty
        }
        return false;
    }

    // Extract All Claims
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extract Username
    public String extractUserId(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract Roles
    public String extractRole(String token) {
        return extractAllClaims(token).get("role").toString();
    }

}

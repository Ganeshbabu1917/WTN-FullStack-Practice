
package com.example.auth_service.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.example.auth_service.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private SecretKey getSigningKey() {

        byte[] keyBytes =
                Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate JWT Token
    public String generateToken(User user) {

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .subject(user.getEmail())
                .issuer("auth-service")
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .claim("studentId", user.getStudentId())
                .issuedAt(new Date(currentTime))
                .expiration(
                        new Date(currentTime + jwtExpiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    // Extract All Claims
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .requireIssuer("auth-service")
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extract Email
    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    // Extract Role
    public String extractRole(String token) {

        return extractAllClaims(token)
                .get("role", String.class);
    }

    // Extract Student ID
    public Integer extractStudentId(String token) {

        return extractAllClaims(token)
                .get("studentId", Integer.class);
    }

    // Extract Expiration Date
    public Date extractExpiration(String token) {

        return extractAllClaims(token).getExpiration();
    }

    // Check Token Expiration
    private boolean isTokenExpired(String token) {

        return extractExpiration(token)
                .before(new Date());
    }

    // Validate JWT Token
    public boolean isTokenValid(
            String token, UserDetails userDetails) {

        String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && userDetails.isEnabled()
                && userDetails.isAccountNonLocked()
                && userDetails.isAccountNonExpired()
                && userDetails.isCredentialsNonExpired()
                && !isTokenExpired(token);
    }
}

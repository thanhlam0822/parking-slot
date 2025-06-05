package com.example.user_service.utils;

import com.example.user_service.config.CustomUserDetails;
import com.example.user_service.enums.Gender;
import com.example.user_service.enums.Role;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expired}")
    private Long jwtExpiration;

    public static final SignatureAlgorithm SIGNATURE_ALGORITHM = SignatureAlgorithm.HS512;

    public String generateToken(Authentication authentication) {
        if (!authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Authentication is not valid");
        }
        return generateToken((CustomUserDetails) authentication.getPrincipal());
    }

    public String generateToken(CustomUserDetails userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        Map<String, Object> claims = getCustomClaims(userDetails);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SIGNATURE_ALGORITHM, secret)
                .compact();
    }

    private Map<String, Object> getCustomClaims(CustomUserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userDetails.getUserId());
        claims.put("name", userDetails.getName());
        claims.put("role", userDetails.getRole().name());
        claims.put("avatarUrl", userDetails.getAvatarUrl());
        claims.put("email", userDetails.getEmail());
        claims.put("phoneNumber", userDetails.getPhoneNumber());
        claims.put("birthday", userDetails.getBirthday());
        claims.put("gender", userDetails.getGender().name());
        claims.put("address", userDetails.getAddress());
        return claims;
    }

    public CustomUserDetails parseToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();

        return CustomUserDetails.builder()
                .email(claims.getSubject())
                .name(claims.get("name", String.class))
                .userId(claims.get("userId", Long.class))
                .role(Role.valueOf(claims.get("role", String.class)))
                .avatarUrl(claims.get("avatarUrl", String.class))
                .email(claims.get("email",String.class))
                .phoneNumber(claims.get("phoneNumber",String.class))
                .birthday(claims.get("birthday", LocalDate.class))
                .gender(Gender.valueOf(claims.get("gender", String.class)))
                .address(claims.get("address",String.class))
                .build();
    }

    /**
     * Extracts the username (subject) from the given JWT token.
     *
     * @param token the JWT token from which the username will be extracted; must be a valid token.
     * @return the username (subject) contained in the token.
     */
    public String parseUsernameFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }


    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException | ExpiredJwtException | UnsupportedJwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
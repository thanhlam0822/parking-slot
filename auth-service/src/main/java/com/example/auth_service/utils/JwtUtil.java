package com.example.auth_service.utils;


import com.example.auth_service.config.CustomUserDetails;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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

    public String generateToken(CustomUserDetails userDetails, Long internalUserId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        Map<String, Object> claims = getCustomClaims(userDetails, internalUserId);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SIGNATURE_ALGORITHM, secret)
                .compact();
    }

    private Map<String, Object> getCustomClaims(CustomUserDetails userDetails, Long internalUserId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("authId", userDetails.getAuthId());
        claims.put("userId", internalUserId);
        claims.put("role", userDetails.getRole());
        claims.put("email", userDetails.getEmail());
        return claims;
    }
}
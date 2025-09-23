package com.example.parking_lot_service.utils;


import com.example.parking_lot_service.security.CustomUserDetails;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

//    @Value("${jwt.secret}")
    private String secret;
//    @Value("${jwt.expired}")
    private Long jwtExpiration;


    public CustomUserDetails parseToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();

        return CustomUserDetails.builder()
                .email(claims.getSubject())
                .userId(claims.get("userId", Long.class))
                .role(claims.get("role", String.class))
                .build();
    }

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
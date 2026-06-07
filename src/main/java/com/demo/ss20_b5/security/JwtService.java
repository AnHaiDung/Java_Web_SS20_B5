package com.demo.ss20_b5.security;

import com.demo.ss20_b5.entity.AuthSession;
import com.demo.ss20_b5.entity.FanAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class JwtService {
    @Value("${jwt-secret}")
    private String jwtSecret;

    @Value("${jwt-expired}")
    private Long accessExpired;

    @Value("${jwt-refresh-expired}")
    private Long refreshExpired;

    public String generateAccessToken(FanAccount fan, AuthSession session) {
        List<String> roles = Stream.of(fan.getRole()).collect(Collectors.toList());

        return buildToken(
                fan.getEmail(),
                Map.of("roles", roles, "fanId", fan.getId(), "sessionId", session.getId()),
                accessExpired
        );
    }

    public String generateRefreshToken(FanAccount fan) {
        return buildToken(fan.getEmail(), Map.of("fanId", fan.getId()), refreshExpired);
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getEmail(String token) {
        return getClaims(token).getSubject();
    }

    public Long getSessionId(String token) {
        Number sessionId = getClaims(token).get("sessionId", Number.class);
        return sessionId.longValue();
    }

    public boolean isValid(String token) {
        return getClaims(token).getExpiration().after(new Date());
    }

    private String buildToken(String subject, Map<String, Object> claims, Long expiredTime) {
        Date now = new Date();
        Date expiredAt = new Date(now.getTime() + expiredTime);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiredAt)
                .signWith(getKey())
                .compact();
    }

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}

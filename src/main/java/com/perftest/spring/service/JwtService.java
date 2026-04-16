package com.perftest.spring.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private static final String SECRET = "spring-benchmark-local-secret-key-1234567890";
  private static final long TOKEN_LIFETIME_SECONDS = 3600;

  private SecretKey signingKey() {
    return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
  }

  public String createToken(String email) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(email)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(TOKEN_LIFETIME_SECONDS)))
        .signWith(signingKey())
        .compact();
  }

  public String parseEmail(String token) {
    Claims claims = Jwts.parser()
        .verifyWith(signingKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
    return claims.getSubject();
  }
}

package com.perftest.spring.controller;

import com.perftest.spring.model.Credentials;
import com.perftest.spring.model.TestUser;
import com.perftest.spring.service.JwtService;
import com.perftest.spring.service.UserStore;
import io.jsonwebtoken.JwtException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

  private final UserStore userStore;
  private final JwtService jwtService;

  public AuthController(UserStore userStore, JwtService jwtService) {
    this.userStore = userStore;
    this.jwtService = jwtService;
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, String>> login(@RequestBody Credentials credentials) {
    TestUser user = userStore.findByEmailAndPassword(credentials.email(), credentials.password());
    if (user == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Unauthorized"));
    }

    String token = jwtService.createToken(user.email());
    return ResponseEntity.ok(Map.of("token", token));
  }

  @GetMapping("/userinfo")
  public ResponseEntity<Map<String, Object>> userInfo(
      @RequestHeader(value = "SpringToken", required = false) String springToken,
      @RequestHeader(value = "Authorization", required = false) String authorization
  ) {
    String token = extractToken(springToken, authorization);
    if (token == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Missing token"));
    }

    final String email;
    try {
      email = jwtService.parseEmail(token);
    } catch (JwtException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid token"));
    }

    TestUser user = userStore.findByEmail(email);
    if (user == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
    }

    return ResponseEntity.ok(Map.of(
        "email", user.email(),
        "values", user.values()
    ));
  }

  private String extractToken(String springToken, String authorization) {
    if (springToken != null && !springToken.isBlank()) {
      return springToken;
    }

    if (authorization != null && authorization.startsWith("Bearer ")) {
      return authorization.substring(7);
    }

    return null;
  }
}

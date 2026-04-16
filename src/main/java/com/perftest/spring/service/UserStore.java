package com.perftest.spring.service;

import com.perftest.spring.model.TestUser;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserStore {

  private final List<TestUser> users = List.of(
      new TestUser("user10@test.com", "test", 10),
      new TestUser("user25@test.com", "test", 25),
      new TestUser("user50@test.com", "test", 50),
      new TestUser("user100@test.com", "test", 100),
      new TestUser("user200@test.com", "test", 200)
  );

  public TestUser findByEmailAndPassword(String email, String password) {
    return users.stream()
        .filter(user -> user.email().equals(email) && user.password().equals(password))
        .findFirst()
        .orElse(null);
  }

  public TestUser findByEmail(String email) {
    return users.stream()
        .filter(user -> user.email().equals(email))
        .findFirst()
        .orElse(null);
  }
}

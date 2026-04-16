package com.perftest.spring.service;

import com.perftest.spring.model.TestUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserStore {

  private static final String BACKEND_TAG = "spring";

  private final JdbcTemplate jdbcTemplate;

  public UserStore(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public TestUser findByEmailAndPassword(String email, String password) {
    return jdbcTemplate.query(
        "SELECT email, password, values_count FROM benchmark_users WHERE email = ? AND password = ? AND backend_tag = ?",
        (rs, rowNum) -> new TestUser(
            rs.getString("email"),
            rs.getString("password"),
            rs.getInt("values_count")
        ),
        email,
        password,
        BACKEND_TAG
    ).stream().findFirst().orElse(null);
  }

  public TestUser findByEmail(String email) {
    return jdbcTemplate.query(
        "SELECT email, password, values_count FROM benchmark_users WHERE email = ? AND backend_tag = ?",
        (rs, rowNum) -> new TestUser(
            rs.getString("email"),
            rs.getString("password"),
            rs.getInt("values_count")
        ),
        email,
        BACKEND_TAG
    ).stream().findFirst().orElse(null);
  }
}

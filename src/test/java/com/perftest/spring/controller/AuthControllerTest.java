package com.perftest.spring.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perftest.spring.model.TestUser;
import com.perftest.spring.service.JwtService;
import com.perftest.spring.service.UserStore;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private UserStore userStore;

  @MockBean
  private JwtService mockedJwtService;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  void loginSuccessReturnsToken() throws Exception {
    given(userStore.findByEmailAndPassword("user10@test.com", "test"))
        .willReturn(new TestUser("user10@test.com", "test", 10));
    given(mockedJwtService.createToken("user10@test.com")).willReturn("token-abc");

    mockMvc.perform(post("/api/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(Map.of("email", "user10@test.com", "password", "test"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("token-abc"));
  }

  @Test
  void loginFailureReturns401() throws Exception {
    given(userStore.findByEmailAndPassword("user10@test.com", "wrong")).willReturn(null);

    mockMvc.perform(post("/api/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(Map.of("email", "user10@test.com", "password", "wrong"))))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void userInfoAcceptsAuthorizationHeader() throws Exception {
    given(mockedJwtService.parseEmail("token-abc")).willReturn("user10@test.com");
    given(userStore.findByEmail("user10@test.com"))
        .willReturn(new TestUser("user10@test.com", "test", 10));

    mockMvc.perform(get("/api/userinfo")
            .header("Authorization", "Bearer token-abc"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("user10@test.com"));
  }
}

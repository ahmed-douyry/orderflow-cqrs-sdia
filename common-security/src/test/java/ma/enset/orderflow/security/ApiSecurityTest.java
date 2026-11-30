package ma.enset.orderflow.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;

@SpringBootTest(classes = ApiSecurityTest.TestApplication.class)
@AutoConfigureMockMvc
class ApiSecurityTest {
  @SpringBootConfiguration
  @EnableAutoConfiguration
  @Import({ApiSecurity.class, TestController.class})
  static class TestApplication {}

  @RestController
  static class TestController {
    @GetMapping("/api/test")
    String read() {
      return "ok";
    }

    @PostMapping("/api/test")
    String write() {
      return "ok";
    }
  }

  @Autowired MockMvc mvc;
  @MockitoBean JwtDecoder decoder;

  @BeforeEach
  void tokens() {
    for (String role : List.of("USER", "ADMIN")) {
      when(decoder.decode(role))
          .thenReturn(
              Jwt.withTokenValue(role)
                  .header("alg", "RS256")
                  .subject("test")
                  .issuedAt(Instant.now())
                  .expiresAt(Instant.now().plusSeconds(120))
                  .claim("realm_access", Map.of("roles", List.of(role)))
                  .build());
    }
  }

  @Test
  void anonymousIsUnauthorized() throws Exception {
    mvc.perform(get("/api/test")).andExpect(status().isUnauthorized());
  }

  @Test
  void userCanRead() throws Exception {
    mvc.perform(get("/api/test").header("Authorization", "Bearer USER")).andExpect(status().isOk());
  }

  @Test
  void userCannotWrite() throws Exception {
    mvc.perform(post("/api/test").header("Authorization", "Bearer USER"))
        .andExpect(status().isForbidden());
  }

  @Test
  void adminCanWrite() throws Exception {
    mvc.perform(post("/api/test").header("Authorization", "Bearer ADMIN"))
        .andExpect(status().isOk());
  }
}

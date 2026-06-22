package com.study.appa.web;

import com.study.appa.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DemoController.class)
@Import(SecurityConfig.class)
class DemoControllerSecurityTest {

    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder jwtDecoder;

    @Test
    void publicPingIsOpen() throws Exception {
        mvc.perform(get("/api/public/ping")).andExpect(status().isOk());
    }

    @Test
    void meRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminForbiddenForUserRole() throws Exception {
        mvc.perform(get("/api/admin/secret")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminAllowedForAdminRole() throws Exception {
        mvc.perform(get("/api/admin/secret")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    // Converter-wiring tests: stub JwtDecoder + send real Bearer header so the
    // configured KeycloakRealmRoleConverter runs through the full filter chain.

    @Test
    void adminAllowedWhenRealmAccessHasAdmin_throughConverter() throws Exception {
        Jwt jwt = Jwt.withTokenValue("admin-token")
                .header("alg", "RS256")
                .subject("user-admin")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("realm_access", Map.of("roles", List.of("ADMIN")))
                .build();
        Mockito.when(jwtDecoder.decode("admin-token")).thenReturn(jwt);

        mvc.perform(get("/api/admin/secret").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());
    }

    @Test
    void adminForbiddenWhenRealmAccessOnlyUser_throughConverter() throws Exception {
        Jwt jwt = Jwt.withTokenValue("user-token")
                .header("alg", "RS256")
                .subject("user-user")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("realm_access", Map.of("roles", List.of("USER")))
                .build();
        Mockito.when(jwtDecoder.decode("user-token")).thenReturn(jwt);

        mvc.perform(get("/api/admin/secret").header("Authorization", "Bearer user-token"))
                .andExpect(status().isForbidden());
    }
}

package com.study.appb.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakRealmRoleConverterTest {

    @Test
    void mapsRealmRolesToRoleAuthorities() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of("USER", "ADMIN")))
                .build();

        var authorities = new KeycloakRealmRoleConverter().convert(jwt);

        assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void emptyWhenNoRealmAccess() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("sub", "x").build();

        assertThat(new KeycloakRealmRoleConverter().convert(jwt)).isEmpty();
    }
}

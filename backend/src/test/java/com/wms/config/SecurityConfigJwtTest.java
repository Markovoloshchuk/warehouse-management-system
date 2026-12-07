
package com.wms.config;

import org.junit.jupiter.api.Test;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigJwtTest {

    private final JwtAuthenticationConverter converter =
            new SecurityConfig().jwtAuthenticationConverter();

    @Test
    void convert_mapsRealmRolesToSpringAuthorities() {
        Jwt jwt = createJwt(
                Map.of("roles", List.of("USER", "ADMIN"))
        );

        Collection<GrantedAuthority> authorities =
                converter.convert(jwt).getAuthorities();

        assertTrue(authorities.contains(
                new SimpleGrantedAuthority("ROLE_USER")
        ));

        assertTrue(authorities.contains(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        ));
    }

    @Test
    void convert_preservesScopeAuthorities() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("scope", "openid profile")
                .build();

        Collection<GrantedAuthority> authorities =
                converter.convert(jwt).getAuthorities();

        assertTrue(authorities.contains(
                new SimpleGrantedAuthority("SCOPE_openid")
        ));

        assertTrue(authorities.contains(
                new SimpleGrantedAuthority("SCOPE_profile")
        ));
    }

    @Test
    void convert_handlesMissingRealmRoles() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("sub", "test-user")
                .build();

        Collection<GrantedAuthority> authorities =
                converter.convert(jwt).getAuthorities();

        assertFalse(authorities.contains(
                new SimpleGrantedAuthority("ROLE_USER")
        ));

        assertFalse(authorities.contains(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        ));
    }

    private Jwt createJwt(Map<String, Object> realmAccess) {
        return Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("sub", "test-user")
                .claim("realm_access", realmAccess)
                .build();
    }
}

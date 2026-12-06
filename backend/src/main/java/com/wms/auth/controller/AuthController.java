package com.wms.auth.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AuthController {

    @GetMapping("/api/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {
        return csrfToken;
    }

    @GetMapping("/api/auth/me")
    public CurrentUser currentUser(Authentication authentication) {
        String username = authentication.getName();

        Object principal = authentication.getPrincipal();

        if (principal instanceof OidcUser oidcUser) {
            String preferredUsername =
                    oidcUser.getClaimAsString("preferred_username");

            if (preferredUsername != null) {
                username = preferredUsername;
            }
        } else if (principal instanceof Jwt jwt) {
            String preferredUsername =
                    jwt.getClaimAsString("preferred_username");

            if (preferredUsername != null) {
                username = preferredUsername;
            }
        }

        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();

        return new CurrentUser(username, authorities);
    }

    public record CurrentUser(
            String username,
            List<String> authorities
    ) {
    }
}
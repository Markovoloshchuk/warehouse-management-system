package com.wms.product.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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

        if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
            Object preferredUsername =
                    oidcUser.getClaims().get("preferred_username");

            if (preferredUsername instanceof String value) {
                username = value;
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
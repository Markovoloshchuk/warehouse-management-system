
package com.wms.common.web.argumentresolver;

import com.wms.common.web.annotation.CurrentUsername;

import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.security.Principal;

@Component
public class CurrentUsernameArgumentResolver
        implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {

        return parameter.hasParameterAnnotation(CurrentUsername.class)
                && String.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {

        Principal principal = webRequest.getUserPrincipal();

        if (!(principal instanceof Authentication authentication)
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "No authenticated user found in the current request"
            );
        }

        Object authenticationPrincipal = authentication.getPrincipal();

        // Extract preferred_username from Keycloak OIDC authentication.
        if (authenticationPrincipal instanceof OidcUser oidcUser) {

            String preferredUsername =
                    oidcUser.getClaimAsString("preferred_username");

            if (preferredUsername != null
                    && !preferredUsername.isBlank()) {
                return preferredUsername;
            }
        }

        // Extract preferred_username from a JWT token.
        if (authenticationPrincipal instanceof Jwt jwt) {

            String preferredUsername =
                    jwt.getClaimAsString("preferred_username");

            if (preferredUsername != null
                    && !preferredUsername.isBlank()) {
                return preferredUsername;
            }
        }

        // Fallback for other authentication types.
        return authentication.getName();
    }
}

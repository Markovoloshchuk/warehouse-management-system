
package com.wms.common.web.argumentresolver;

import com.wms.common.web.annotation.CurrentUsername;

import org.junit.jupiter.api.Test;

import org.springframework.core.MethodParameter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CurrentUsernameArgumentResolverTest {

    private final CurrentUsernameArgumentResolver resolver =
            new CurrentUsernameArgumentResolver();

    @Test
    void supportsParameter_returnsTrueForAnnotatedStringParameter()
            throws Exception {

        MethodParameter parameter = getParameter(
                "annotatedParameter",
                String.class
        );

        assertTrue(resolver.supportsParameter(parameter));
    }

    @Test
    void supportsParameter_returnsFalseForUnannotatedParameter()
            throws Exception {

        MethodParameter parameter = getParameter(
                "unannotatedParameter",
                String.class
        );

        assertFalse(resolver.supportsParameter(parameter));
    }

    @Test
    void supportsParameter_returnsFalseForNonStringParameter()
            throws Exception {

        MethodParameter parameter = getParameter(
                "annotatedObjectParameter",
                Object.class
        );

        assertFalse(resolver.supportsParameter(parameter));
    }

    @Test
    void resolveArgument_returnsPreferredUsernameFromJwt()
            throws Exception {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("sub", "keycloak-subject")
                .claim("preferred_username", "warehouse-user")
                .build();

        Authentication authentication = new JwtAuthenticationToken(
                jwt,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setUserPrincipal(authentication);

        Object result = resolver.resolveArgument(
                getParameter("annotatedParameter", String.class),
                new ModelAndViewContainer(),
                new ServletWebRequest(request),
                null
        );

        assertEquals("warehouse-user", result);
    }

    @Test
    void resolveArgument_fallsBackToAuthenticationName()
            throws Exception {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "warehouse-user",
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setUserPrincipal(authentication);

        Object result = resolver.resolveArgument(
                getParameter("annotatedParameter", String.class),
                new ModelAndViewContainer(),
                new ServletWebRequest(request),
                null
        );

        assertEquals("warehouse-user", result);
    }

    @Test
    void resolveArgument_throwsExceptionWithoutAuthentication()
            throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();

        assertThrows(
                AuthenticationCredentialsNotFoundException.class,
                () -> resolver.resolveArgument(
                        getParameter("annotatedParameter", String.class),
                        new ModelAndViewContainer(),
                        new ServletWebRequest(request),
                        null
                )
        );
    }

    private MethodParameter getParameter(
            String methodName,
            Class<?> parameterType
    ) throws NoSuchMethodException {

        Method method = TestController.class.getDeclaredMethod(
                methodName,
                parameterType
        );

        return new MethodParameter(method, 0);
    }

    static class TestController {

        public void annotatedParameter(
                @CurrentUsername String username
        ) {
        }

        public void unannotatedParameter(String username) {
        }

        public void annotatedObjectParameter(
                @CurrentUsername Object username
        ) {
        }
    }
}

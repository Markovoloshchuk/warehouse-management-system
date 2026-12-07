
package com.wms.config;

import com.wms.common.web.argumentresolver.CurrentUsernameArgumentResolver;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class CurrentUsernameWebMvcConfig
        implements WebMvcConfigurer {

    private final CurrentUsernameArgumentResolver resolver;

    public CurrentUsernameWebMvcConfig(
            CurrentUsernameArgumentResolver resolver
    ) {
        this.resolver = resolver;
    }

    @Override
    public void addArgumentResolvers(
            List<HandlerMethodArgumentResolver> resolvers
    ) {
        resolvers.add(resolver);
    }
}

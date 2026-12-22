package com.blogs.common.security;

import com.blogs.common.redis.TokenDenylistService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class CommonSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public KeycloakJwtAuthenticationConverter keycloakJwtAuthenticationConverter() {
        return new KeycloakJwtAuthenticationConverter();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(TokenDenylistService.class)
    public JwtDenylistFilter jwtDenylistFilter(TokenDenylistService tokenDenylistService) {
        return new JwtDenylistFilter(tokenDenylistService);
    }
}

package com.blogs.blog.shared.interfaces.config;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cấu hình bảo mật cho blog-service:
 * - Public GET cho /api/v1/tags/** và /actuator/**.
 * - Các endpoint /api/v1/admin/tags/** yêu cầu JWT hợp lệ và permission 'tag:write'.
 * - Kiểm tra JWT JTI denylist qua JwtDenylistFilter.
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final KeycloakJwtAuthenticationConverter jwtAuthenticationConverter;
    private final JwtDenylistFilter jwtDenylistFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/info", "/actuator/prometheus", "/actuator/metrics").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/tags/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/posts/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/pages/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/settings").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/seo/**").permitAll()
                        .requestMatchers("/api/v1/admin/tags/**").hasAuthority("tag:write")
                        .requestMatchers("/api/v1/admin/posts/**").hasAuthority("post:write")
                        .requestMatchers("/api/v1/admin/media/**").hasAuthority("media:write")
                        .requestMatchers("/api/v1/admin/pages/**").hasAuthority("page:write")
                        .requestMatchers("/api/v1/admin/settings/**").hasAuthority("settings:write")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                )
                .addFilterAfter(jwtDenylistFilter, BearerTokenAuthenticationFilter.class);

        return http.build();
    }
}


package com.br.corebyte.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter converter,
            @Value("${app.swagger.public:false}") boolean publicSwagger
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> {
                    if (publicSwagger) {
                        auth.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll();
                    } else {
                        auth.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").hasRole("ADMIN");
                    }
                    auth.requestMatchers(
                                HttpMethod.POST,
                                "/v1/auth/login",
                                "/v1/corebyte-user"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/v1/corebyte-product",
                                "/v1/corebyte-product/**"
                        ).permitAll()

                        .requestMatchers(
                                "/v1/corebyte-product",
                                "/v1/corebyte-product/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/v1/corebyte-user",
                                "/v1/corebyte-user/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/v1/corebyte-cart/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated();
                })

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(converter)
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authorities =
                new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authorities
        );

        return converter;
    }
}

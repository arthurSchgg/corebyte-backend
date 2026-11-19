package com.br.corebyte.config;

import com.br.corebyte.entity.User;
import com.br.corebyte.repository.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${security.jwt.secret-base64}")
            String secret
    ) {
        byte[] bytes = Base64.getDecoder()
                .decode(secret);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT secret must have at least 32 bytes"
            );
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(key)
        );
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey key,
            UserRepository userRepository
    ) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> activeUserValidator =
                jwt -> {
                    try {
                        UUID id = UUID.fromString(
                                jwt.getSubject()
                        );

                        Optional<User> user =
                                userRepository.findById(id);

                        Object versionClaim = jwt.getClaim("token_version");
                        boolean valid = user.isPresent()
                                && user.get().isActive()
                                && user.get().getRole() != null
                                && user.get().getRole().name()
                                .equals(jwt.getClaimAsString("role"))
                                && versionClaim instanceof Number version
                                && version.longValue() == user.get().getTokenVersion();

                        if (valid) {
                            return OAuth2TokenValidatorResult
                                    .success();
                        }
                    } catch (IllegalArgumentException ex) {
                        // Invalid user ID in token.
                    }

                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error(
                                    "invalid_token",
                                    "Account is inactive or invalid",
                                    null
                            )
                    );
                };

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(
                                "corebyte-api"
                        ),
                        activeUserValidator
                )
        );

        return decoder;
    }
}

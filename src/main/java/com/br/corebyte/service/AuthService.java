package com.br.corebyte.service;

import com.br.corebyte.dto.user.LoginRequestDTO;
import com.br.corebyte.dto.user.TokenResponseDTO;
import com.br.corebyte.entity.User;
import com.br.corebyte.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public TokenResponseDTO login(LoginRequestDTO request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = repository.findByEmailIgnoreCase(email)
                .orElseThrow(
                        () -> new BadCredentialsException(
                                "Invalid credentials"
                        )
                );

        if (!user.isActive() ||
                !passwordEncoder.matches(
                        request.password(),
                        user.getPassword()
                )) {
            throw new BadCredentialsException(
                    "Invalid credentials"
            );
        }

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("corebyte-api")
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(
                        now.plus(15, ChronoUnit.MINUTES)
                )
                .claim("role", user.getRole().name())
                .claim("token_version", user.getTokenVersion())
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new TokenResponseDTO(
                token,
                "Bearer",
                900
        );
    }
}

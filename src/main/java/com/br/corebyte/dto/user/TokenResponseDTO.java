package com.br.corebyte.dto.user;

public record TokenResponseDTO(


        String accessToken,

        String tokenType,

        long expiresIn
) {}

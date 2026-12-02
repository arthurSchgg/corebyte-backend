package com.br.corebyte.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "User response data")
public record UserResponseDTO(

        @Schema(description = "User identifier")
        UUID id,

        @Schema(description = "User name")
        String name,

        @Schema(description = "User email")
        String email,

        @Schema(description = "Account creation date")
        LocalDateTime createdAt

) {
}

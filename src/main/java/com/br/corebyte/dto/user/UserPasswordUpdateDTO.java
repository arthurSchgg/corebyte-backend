package com.br.corebyte.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserPasswordUpdateDTO(

        @Schema(
                description = "Current user password",
                example = "********"
        )
        @NotBlank(message = "The current password cannot be empty")
        String currentPassword,

        @Schema(
                description = "New user password",
                example = "********"
        )
        @NotBlank(message = "The new password cannot be empty")
        @Size(min = 8, max = 72,
                message = "The password must contain between 8 and 72 characters"
        )
        String newPassword

) {
}

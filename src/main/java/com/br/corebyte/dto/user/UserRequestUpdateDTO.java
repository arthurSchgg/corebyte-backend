package com.br.corebyte.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Input data for updating a User")
public record UserRequestUpdateDTO(

        @Schema(
                description = "User name",
                example = "John Doe"
        )
        @NotBlank(message = "The name cannot be empty")
        @Size(max = 300, message = "The name must have a maximum of 300 characters")
        String name,

        @Schema(
                description = "User email",
                example = "user@example.com"
        )
        @NotBlank(message = "The email cannot be empty")
        @Email(message = "The email must be valid")
        @Size(max = 254, message = "The email must have a maximum of 254 characters")
        String email,

        @Schema(
                description = "User password; it must be stored as a secure hash",
                example = "********"
        )
        @NotBlank(message = "The password cannot be empty")
        @Size(min = 8, max = 72,
                message = "The password must contain between 8 and 72 characters"
        )
        String password
) {
}

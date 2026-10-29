package com.br.corebyte.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Input data for updating a Product")
public record ProductRequestUpdateDTO(

        @Schema(
                description = "Identifier of Product",
                example = "f47ac10b-58cc-4372-a567-0e02b2c3d479"
        )
        @NotBlank(message = "The ID cannot be empty")
        UUID id,

        @Schema(
                description = "Graphics Card",
                example = "RTX 5090"
        )
        @NotBlank(message = "The name cannot be empty")
        @Size(max = 300, message = "The name must have a maximum of 300 characters")
        String name,

        @Schema(
                description = "Description of product",
                example = "A very good board"
        )
        @NotBlank(message = "The description cannot be empty")
        @Size(max = 1000, message = "The description must be a maximum of 1000 characters.")
        String description,

        @Schema(
                description = "Price of product",
                example = "R$3000.00"
        )
        @NotBlank(message = "The price cannot be empty")
        @DecimalMin(value = "0.01", message = "The price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "The price must have up to 8 whole digits and 2 decimal places.")
        BigDecimal price,

        @Schema(
                description = "Inventory of products",
                example = "100"
        )
        @NotNull(message = "Inventory is mandatory")
        @PositiveOrZero(message = "Inventory cannot be negative")
        Integer stock,

        @Schema(
                description = "Image URL of product",
                example = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQmKdoGjsLNNvwKOSnuADUfqqs1Fm3e-jJJRIh6KV_Vgw&s=10"
        )
        String imageUrl

) {
}

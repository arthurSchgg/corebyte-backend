package com.br.corebyte.dto.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

@Schema(description = "Input data for adding a product to the cart")
public record AddCartItemRequestDTO(

        @Schema(
                description = "UUID of the product to add",
                example = "f47ac10b-58cc-4372-a567-0e02b2c3d479"
        )
        @NotNull(message = "The product ID cannot be null")
        UUID productId,

        @Schema(
                description = "Quantity of the product to add",
                example = "2"
        )
        @NotNull(message = "The quantity is required")
        @Positive(message = "The quantity must be greater than zero")
        Integer quantity
) {
}

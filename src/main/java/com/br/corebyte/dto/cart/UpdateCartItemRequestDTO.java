package com.br.corebyte.dto.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Input data for updating a cart item's quantity")
public record UpdateCartItemRequestDTO(

        @Schema(
                description = "New quantity of the product",
                example = "3"
        )
        @NotNull(message = "The quantity is required")
        @Positive(message = "The quantity must be greater than zero")
        Integer quantity
) {
}

package com.br.corebyte.dto.cart;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Cart item response data")
public record CartItemResponseDTO(

        @Schema(description = "Cart item identifier")
        UUID id,

        @Schema(description = "Product identifier")
        UUID productId,

        @Schema(description = "Product name", example = "RTX 5090")
        String productName,

        @Schema(description = "Product image URL")
        String imageUrl,

        @Schema(description = "Current unit price", example = "3000.00")
        BigDecimal unitPrice,

        @Schema(description = "Quantity of the product", example = "2")
        Integer quantity,

        @Schema(description = "Subtotal for this item", example = "6000.00")
        BigDecimal subtotal
) {
}

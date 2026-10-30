package com.br.corebyte.dto.cart;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Schema(description = "Shopping cart response data")
public record CartResponseDTO(

        @Schema(description = "Cart identifier")
        UUID id,

        @Schema(description = "Identifier of the cart owner")
        UUID userId,

        @Schema(description = "Date and time when the cart was created")
        LocalDateTime createdAt,

        @Schema(description = "Products currently in the cart")
        List<CartItemResponseDTO> items,

        @Schema(description = "Total value of all cart items", example = "6000.00")
        BigDecimal total
) {
}

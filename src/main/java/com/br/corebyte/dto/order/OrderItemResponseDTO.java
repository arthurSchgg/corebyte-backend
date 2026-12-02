package com.br.corebyte.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponseDTO(

        UUID productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal

) {}

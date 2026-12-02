package com.br.corebyte.dto.product;

import com.br.corebyte.enums.ProductCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Product response data")
public record ProductResponseDTO(

        UUID id,

        String name,

        String description,

        BigDecimal price,

        Integer stock,

        String imageUrl,

        ProductCategory category

) {
}

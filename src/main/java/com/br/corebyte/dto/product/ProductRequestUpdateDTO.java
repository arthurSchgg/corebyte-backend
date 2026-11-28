
package com.br.corebyte.dto.product;

import com.br.corebyte.enums.ProductCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Input data for updating a Product")
public record ProductRequestUpdateDTO(

        @Schema(
                description = "Product name",
                example = "RTX 5090"
        )
        @NotBlank(message = "The name cannot be empty")
        @Size(max = 300, message = "The name must have a maximum of 300 characters")
        String name,

        @Schema(
                description = "Product description",
                example = "A very good graphics card"
        )
        @NotBlank(message = "The description cannot be empty")
        @Size(max = 1000, message = "The description must have a maximum of 1000 characters")
        String description,

        @Schema(
                description = "Product price",
                example = "3000.00"
        )
        @NotNull(message = "The price cannot be null")
        @DecimalMin(value = "0.01", message = "The price must be greater than zero")
        @Digits(integer = 8, fraction = 2,
                message = "The price must have up to 8 integer digits and 2 decimal places")
        BigDecimal price,

        @Schema(
                description = "Available inventory",
                example = "100"
        )
        @NotNull(message = "Inventory is mandatory")
        @PositiveOrZero(message = "Inventory cannot be negative")
        Integer stock,

        @Schema(
                description = "Product image URL",
                example = "https://example.com/rtx5090.jpg"
        )
        @NotBlank(message = "The image URL cannot be empty")
        @Size(max = 2048, message = "The image URL must have a maximum of 2048 characters")
        String imageUrl,

        @Schema(description = "Category shown in the storefront", example = "GRAPHICS_CARDS")
        @NotNull(message = "Product category is required")
        ProductCategory category

) {
}

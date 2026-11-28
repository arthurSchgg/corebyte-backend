package com.br.corebyte.controller;

import com.br.corebyte.dto.price.PriceComparisonResponseDTO;
import com.br.corebyte.service.PriceComparisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/price-comparison")
@SecurityRequirement(name = "bearerAuth")
public class PriceComparisonController {
    private final PriceComparisonService service;

    public PriceComparisonController(PriceComparisonService service) {
        this.service = service;
    }

    @GetMapping("/products/{productId}")
    @Operation(summary = "Compare external marketplace offers for a Corebyte product",
            description = "Searches Google Shopping for the product name. "
                    + "Requires authentication and SERPAPI_KEY. External listings do not change Corebyte prices.")
    public ResponseEntity<PriceComparisonResponseDTO> compare(@PathVariable UUID productId) {
        return ResponseEntity.ok(service.compareProduct(productId));
    }
}

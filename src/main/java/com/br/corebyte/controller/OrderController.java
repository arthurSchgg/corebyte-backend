package com.br.corebyte.controller;

import com.br.corebyte.dto.order.OrderResponseDTO;
import com.br.corebyte.service.OrderService;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("v1/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Place an order once", description = "Send a new UUID in Idempotency-Key for each checkout attempt. Repeating the same key returns the existing order.")
    public ResponseEntity<OrderResponseDTO> checkout(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Unique request UUID, reused only when retrying the same checkout", required = true)
            @RequestHeader("Idempotency-Key") UUID requestId) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                service.checkout(userId, requestId)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<List<OrderResponseDTO>> myOrders(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                service.listByUser(userId)
        );
    }
}


package com.br.corebyte.controller;

import com.br.corebyte.dto.cart.AddCartItemRequestDTO;
import com.br.corebyte.dto.cart.CartResponseDTO;
import com.br.corebyte.dto.cart.UpdateCartItemRequestDTO;
import com.br.corebyte.service.CartService;
import com.br.corebyte.docs.CartControllerDoc;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/v1/me/cart")
public class CartController implements CartControllerDoc{

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @Override
    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addItem(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddCartItemRequestDTO requestDTO) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                service.addItem(userId, requestDTO)
        );
    }

    @Override
    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                service.getCart(userId)
        );
    }

    @Override
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDTO> updateItemQuantity(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateCartItemRequestDTO requestDTO) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                service.updateItemQuantity(userId, itemId, requestDTO)
        );
    }

    @Override
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID itemId) {

        UUID userId = UUID.fromString(jwt.getSubject());

        service.removeItem(userId, itemId);

        return ResponseEntity.noContent().build();
    }
}

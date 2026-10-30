package com.br.corebyte.controller;

import com.br.corebyte.docs.CartControllerDoc;
import com.br.corebyte.dto.cart.AddCartItemRequestDTO;
import com.br.corebyte.dto.cart.CartResponseDTO;
import com.br.corebyte.dto.cart.UpdateCartItemRequestDTO;
import com.br.corebyte.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/corebyte-cart")
public class CartController implements CartControllerDoc {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @Override
    @PostMapping("/users/{userId}/items")
    public ResponseEntity<CartResponseDTO> addItem(@PathVariable UUID userId, @Valid @RequestBody AddCartItemRequestDTO requestDTO) {

        return ResponseEntity.ok(service.addItem(userId, requestDTO));

    }

    @Override
    @GetMapping("/users/{userId}")
    public ResponseEntity<CartResponseDTO> getCart(
            @PathVariable UUID userId) {

        return ResponseEntity.ok(
                service.getCart(userId)
        );
    }

    @Override
    @PutMapping("/users/{userId}/items/{itemsId}")
    public ResponseEntity<CartResponseDTO> updateItemQuantity(@PathVariable UUID userId, @PathVariable UUID itemsId,
                                                              @Valid @RequestBody UpdateCartItemRequestDTO requestDTO) {

        return ResponseEntity.ok(service.updateItemQuantity(userId, itemsId, requestDTO));
    }

    @Override
    @DeleteMapping("/users/{userId}/items/{itemId}")
    public ResponseEntity<Void> removeItem(@PathVariable UUID userId, @PathVariable UUID itemId) {

        service.removeItem(userId, itemId);

        return ResponseEntity.noContent().build();

    }
}

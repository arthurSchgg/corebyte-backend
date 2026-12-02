package com.br.corebyte.repository;

import com.br.corebyte.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    boolean existsByProductId(UUID productId);

}

package com.br.corebyte.repository;

import com.br.corebyte.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrdemItemRepository extends JpaRepository<OrderItem, UUID> {

    boolean existsByProductId(UUID productId);

}

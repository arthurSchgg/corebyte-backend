package com.br.corebyte.repository;

import com.br.corebyte.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByUserIdOrderByCreatedAtDesc(UUID id);

    Optional<Order> findByUserIdAndRequestId(UUID userId, UUID requestId);

}

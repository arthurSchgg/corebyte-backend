package com.br.corebyte.repository;

import com.br.corebyte.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByName(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String nome, UUID id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);
}

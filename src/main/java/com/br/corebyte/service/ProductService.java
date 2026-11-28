package com.br.corebyte.service;

import com.br.corebyte.dto.product.ProductRequestDTO;
import com.br.corebyte.dto.product.ProductRequestUpdateDTO;
import com.br.corebyte.dto.product.ProductResponseDTO;
import com.br.corebyte.enums.ProductCategory;
import com.br.corebyte.entity.Product;
import com.br.corebyte.exception.productException.ProductAlreadyExistsException;
import com.br.corebyte.exception.productException.ProductInUseException;
import com.br.corebyte.exception.productException.ProductNotFoundException;
import com.br.corebyte.mapper.ProductMapper;
import com.br.corebyte.repository.CartItemRepository;
import com.br.corebyte.repository.OrderItemRepository;
import com.br.corebyte.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository repository, ProductMapper mapper, CartItemRepository cartItemRepository,
                          OrderItemRepository orderItemRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public ProductResponseDTO register(ProductRequestDTO requestDTO) {
        if (repository.existsByNameIgnoreCase(requestDTO.name())) {
            throw new ProductAlreadyExistsException(requestDTO.name());
        }

        Product product = mapper.toEntity(requestDTO);

        return mapper.toResponseDTO(repository.save(product));

    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> listAll(Pageable pageable, ProductCategory category, String query) {
        String name = query == null ? "" : query.trim();
        if (name.length() > 150) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query must be at most 150 characters");
        }
        Page<Product> products;
        if (category != null && !name.isEmpty()) {
            products = repository.findByCategoryAndNameContainingIgnoreCase(category, name, pageable);
        } else if (category != null) {
            products = repository.findByCategory(category, pageable);
        } else if (!name.isEmpty()) {
            products = repository.findByNameContainingIgnoreCase(name, pageable);
        } else {
            products = repository.findAll(pageable);
        }
        return products.map(mapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO searchById(UUID id) {
        return repository.findById(id)
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO searchByName(String name) {
        return repository.findByName(name)
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new ProductNotFoundException(name));
    }

    @Transactional
    public ProductResponseDTO update(UUID id, ProductRequestUpdateDTO requestUpdateDTO) {
        Product productUpdate = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (repository.existsByNameIgnoreCaseAndIdNot(
                requestUpdateDTO.name(), id)) {
            throw new ProductAlreadyExistsException(
                    requestUpdateDTO.name()
            );
        }

        mapper.updateEntity(requestUpdateDTO, productUpdate);

        return mapper.toResponseDTO(repository.save(productUpdate));
    }

    @Transactional
    public void delete(UUID id) {
        Product product = repository.findByIdForUpdate(id)
                .orElseThrow(
                        () -> new ProductNotFoundException(id)
                );

        boolean inCart =
                cartItemRepository.existsByProductId(id);

        boolean inOrders =
                orderItemRepository.existsByProductId(id);

        if (inCart || inOrders) {
            throw new ProductInUseException(id);
        }

        repository.delete(product);
    }
}

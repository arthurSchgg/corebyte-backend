package com.br.corebyte.service;

import com.br.corebyte.dto.product.ProductRequestDTO;
import com.br.corebyte.dto.product.ProductRequestUpdateDTO;
import com.br.corebyte.dto.product.ProductResponseDTO;
import com.br.corebyte.entity.Product;
import com.br.corebyte.exception.productException.ProductAlreadyExistsException;
import com.br.corebyte.exception.productException.ProductInUseException;
import com.br.corebyte.exception.productException.ProductNotFoundException;
import com.br.corebyte.mapper.ProductMapper;
import com.br.corebyte.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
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
    public Page<ProductResponseDTO> listAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toResponseDTO);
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
        Product productUpdate = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (repository.existsByNameIgnoreCaseAndIdNot(requestUpdateDTO.name(), id)) {
            throw new ProductAlreadyExistsException(requestUpdateDTO.name());
        }

        productUpdate.setName(requestUpdateDTO.name());
        productUpdate.setDescription(requestUpdateDTO.description());
        productUpdate.setPrice(requestUpdateDTO.price());
        productUpdate.setStock(requestUpdateDTO.stock());
        productUpdate.setImageUrl(requestUpdateDTO.imageUrl());

        return mapper.toResponseDTO(repository.save(productUpdate));
    }

    @Transactional
    public void delete(UUID id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if(cartItemRepository.existsByProductId(id)) {
            throw new ProductInUseException(id);
        }

        repository.delete(product);
    }
}

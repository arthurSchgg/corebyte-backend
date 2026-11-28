package com.br.corebyte.mapper;

import com.br.corebyte.dto.product.ProductRequestDTO;
import com.br.corebyte.dto.product.ProductRequestUpdateDTO;
import com.br.corebyte.dto.product.ProductResponseDTO;
import com.br.corebyte.enums.ProductCategory;
import com.br.corebyte.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductMapper {

    public ProductResponseDTO toResponseDTO(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getImageUrl(),
                product.getCategory()
        );
    }

    public Product toEntity(ProductRequestDTO requestDTO) {
        Product product = new Product();

        product.setName(requestDTO.name());
        product.setDescription(requestDTO.description());
        product.setPrice(requestDTO.price());
        product.setStock(requestDTO.stock());
        product.setImageUrl(requestDTO.imageUrl());
        product.setCategory(requestDTO.category());

        return product;
    }

    public void updateEntity(ProductRequestUpdateDTO requestUpdateDTO, Product product) {

        product.setName(requestUpdateDTO.name());
        product.setDescription(requestUpdateDTO.description());
        product.setPrice(requestUpdateDTO.price());
        product.setStock(requestUpdateDTO.stock());
        product.setImageUrl(requestUpdateDTO.imageUrl());
        product.setCategory(requestUpdateDTO.category());

    }
}

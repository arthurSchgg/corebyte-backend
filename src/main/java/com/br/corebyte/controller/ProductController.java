package com.br.corebyte.controller;

import com.br.corebyte.docs.ProductControllerDoc;
import com.br.corebyte.dto.product.ProductRequestDTO;
import com.br.corebyte.dto.product.ProductRequestUpdateDTO;
import com.br.corebyte.dto.product.ProductResponseDTO;
import com.br.corebyte.enums.ProductCategory;
import com.br.corebyte.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/v1/corebyte-product")
public class ProductController implements ProductControllerDoc {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<ProductResponseDTO> register(@Valid @RequestBody ProductRequestDTO requestDTO) {

        ProductResponseDTO newProduct = service.register(requestDTO);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(newProduct.id())
                .toUri();

        return ResponseEntity.created(uri).body(newProduct);

    }

    @Override
    @GetMapping
    public ResponseEntity<Page<ProductResponseDTO>> listAll(
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false, name = "q") String query,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        return ResponseEntity.ok(service.listAll(pageable, category, query));

    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> searchById(@Valid @PathVariable UUID id) {

        return ResponseEntity.ok(service.searchById(id));

    }

    @Override
    @GetMapping("/search")
    public ResponseEntity<ProductResponseDTO> searchByName(@RequestParam String name) {

        return ResponseEntity.ok(service.searchByName(name));

    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> update(@Valid @PathVariable UUID id, @Valid @RequestBody ProductRequestUpdateDTO requestUpdateDTO) {

        return ResponseEntity.ok(service.update(id, requestUpdateDTO));

    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

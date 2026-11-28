
package com.br.corebyte.docs;

import com.br.corebyte.dto.product.ProductRequestDTO;
import com.br.corebyte.dto.product.ProductRequestUpdateDTO;
import com.br.corebyte.dto.product.ProductResponseDTO;
import com.br.corebyte.enums.ProductCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(
        name = "Products",
        description = "Endpoints for managing products in the Corebyte catalog"
)
public interface ProductControllerDoc {

    @Operation(
            summary = "Register a product",
            description = "Registers a new product in the catalog."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "A product with this name already exists")
    })
    ResponseEntity<ProductResponseDTO> register(ProductRequestDTO requestDTO);


    @Operation(
            summary = "List all products",
            description = "Returns a paginated and sortable list. Optional category and q filters apply across all pages."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
    })
    ResponseEntity<Page<ProductResponseDTO>> listAll(
            @Parameter(description = "Product category, e.g. GRAPHICS_CARDS") ProductCategory category,
            @Parameter(description = "Case-insensitive partial product name") String query,
            @ParameterObject Pageable pageable
    );


    @Operation(
            summary = "Get a product by ID",
            description = "Retrieves a product using its UUID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<ProductResponseDTO> searchById(
            @Parameter(
                    description = "UUID of the product",
                    required = true
            )
            UUID id
    );


    @Operation(
            summary = "Search for a product by name",
            description = "Retrieves a product by its exact name."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<ProductResponseDTO> searchByName(
            @Parameter(
                    description = "Exact name of the product",
                    example = "Mechanical Keyboard",
                    required = true
            )
            String name
    );


    @Operation(
            summary = "Update a product",
            description = "Updates all fields of an existing product."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Another product with this name already exists")
    })
    ResponseEntity<ProductResponseDTO> update(
            @Parameter(
                    description = "UUID of the product to update",
                    required = true
            )
            UUID id,
            ProductRequestUpdateDTO requestUpdateDTO
    );


    @Operation(
            summary = "Delete a product",
            description = "Deletes an existing product using its UUID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<Void> delete(
            @Parameter(
                    description = "UUID of the product to delete",
                    required = true
            )
            UUID id
    );
}

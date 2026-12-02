
package com.br.corebyte.docs;

import com.br.corebyte.dto.cart.AddCartItemRequestDTO;
import com.br.corebyte.dto.cart.CartResponseDTO;
import com.br.corebyte.dto.cart.UpdateCartItemRequestDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

@Tag(
        name = "Shopping Cart",
        description = "Endpoints for managing the authenticated user's shopping cart"
)
public interface CartControllerDoc {

    @Operation(
            summary = "Add a product to the cart",
            description = "Adds a product to the authenticated user's cart. " +
                    "Creates a cart automatically if the user does not have one. " +
                    "If the product is already in the cart, its quantity is increased."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product successfully added to the cart"),
            @ApiResponse(responseCode = "400", description = "Invalid product quantity or request data"),
            @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
            @ApiResponse(responseCode = "404", description = "User or product not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient product stock")
    })
    ResponseEntity<CartResponseDTO> addItem(
            @Parameter(hidden = true)
            Jwt jwt,

            @RequestBody(
                    description = "Product ID and quantity to add",
                    required = true
            )
            AddCartItemRequestDTO requestDTO
    );


    @Operation(
            summary = "Get my cart",
            description = "Retrieves the authenticated user's cart, " +
                    "including its items, subtotals, and total amount."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart successfully retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
            @ApiResponse(responseCode = "404", description = "User or cart not found")
    })
    ResponseEntity<CartResponseDTO> getCart(
            @Parameter(hidden = true)
            Jwt jwt
    );


    @Operation(
            summary = "Update a cart item's quantity",
            description = "Updates the quantity of an existing item " +
                    "in the authenticated user's cart."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart item successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity or request data"),
            @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
            @ApiResponse(responseCode = "404", description = "User, cart, or cart item not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient product stock")
    })
    ResponseEntity<CartResponseDTO> updateItemQuantity(
            @Parameter(hidden = true)
            Jwt jwt,

            @Parameter(
                    name = "itemId",
                    description = "UUID of the cart item to update",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID itemId,

            @RequestBody(
                    description = "New quantity for the cart item",
                    required = true
            )
            UpdateCartItemRequestDTO requestDTO
    );


    @Operation(
            summary = "Remove an item from my cart",
            description = "Removes a specific item from the authenticated user's cart."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cart item successfully removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required or invalid token"),
            @ApiResponse(responseCode = "404", description = "User, cart, or cart item not found")
    })
    ResponseEntity<Void> removeItem(
            @Parameter(hidden = true)
            Jwt jwt,

            @Parameter(
                    name = "itemId",
                    description = "UUID of the cart item to remove",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID itemId
    );
}

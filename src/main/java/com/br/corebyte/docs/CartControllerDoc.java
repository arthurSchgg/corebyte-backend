
package com.br.corebyte.docs;

import com.br.corebyte.dto.cart.AddCartItemRequestDTO;
import com.br.corebyte.dto.cart.CartResponseDTO;
import com.br.corebyte.dto.cart.UpdateCartItemRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(
        name = "Shopping Cart",
        description = "Endpoints for managing user shopping carts"
)
public interface CartControllerDoc {

    @Operation(
            summary = "Add a product to the cart",
            description = "Adds a product to the user's cart. " +
                    "Creates a cart automatically if the user does not have one. " +
                    "If the product is already in the cart, its quantity is increased."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product successfully added to the cart"),
            @ApiResponse(responseCode = "400", description = "Invalid product quantity or request data"),
            @ApiResponse(responseCode = "404", description = "User or product not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient product stock")
    })
    ResponseEntity<CartResponseDTO> addItem(
            @Parameter(
                    name = "userId",
                    description = "UUID of the cart owner",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID userId,

            @RequestBody(
                    description = "Product ID and quantity to add",
                    required = true
            )
            AddCartItemRequestDTO requestDTO
    );


    @Operation(
            summary = "Get a user's cart",
            description = "Retrieves the user's cart, including its items, subtotals, and total amount."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "User or cart not found")
    })
    ResponseEntity<CartResponseDTO> getCart(
            @Parameter(
                    name = "userId",
                    description = "UUID of the cart owner",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID userId
    );


    @Operation(
            summary = "Update a cart item's quantity",
            description = "Updates the quantity of an existing item in the user's cart."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart item successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity"),
            @ApiResponse(responseCode = "404", description = "User, cart, or cart item not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient product stock")
    })
    ResponseEntity<CartResponseDTO> updateItemQuantity(
            @Parameter(
                    name = "userId",
                    description = "UUID of the cart owner",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID userId,

            @Parameter(
                    name = "itemsId",
                    description = "UUID of the cart item to update",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID itemsId,

            @RequestBody(
                    description = "New quantity for the cart item",
                    required = true
            )
            UpdateCartItemRequestDTO requestDTO
    );


    @Operation(
            summary = "Remove an item from the cart",
            description = "Removes a specific item from the user's cart."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cart item successfully removed"),
            @ApiResponse(responseCode = "404", description = "User, cart, or cart item not found")
    })
    ResponseEntity<Void> removeItem(
            @Parameter(
                    name = "userId",
                    description = "UUID of the cart owner",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID userId,

            @Parameter(
                    name = "itemId",
                    description = "UUID of the cart item to remove",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID itemId
    );
}

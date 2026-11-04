
package com.br.corebyte.docs;

import com.br.corebyte.dto.user.UserPasswordUpdateDTO;
import com.br.corebyte.dto.user.UserRequestDTO;
import com.br.corebyte.dto.user.UserRequestUpdateDTO;
import com.br.corebyte.dto.user.UserResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(
        name = "Users",
        description = "Endpoints for managing Corebyte users"
)
public interface UserControllerDoc {

    @Operation(
            summary = "Register a user",
            description = "Creates a new user account."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "A user with this email already exists")
    })
    ResponseEntity<UserResponseDTO> register(
            @RequestBody(
                    description = "User registration data",
                    required = true
            )
            UserRequestDTO requestDTO
    );


    @Operation(
            summary = "List all users",
            description = "Returns a paginated and sortable list of registered users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
    })
    ResponseEntity<Page<UserResponseDTO>> listAll(
            @ParameterObject Pageable pageable
    );


    @Operation(
            summary = "Get a user by ID",
            description = "Retrieves a user using their UUID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    ResponseEntity<UserResponseDTO> searchById(
            @Parameter(
                    description = "UUID of the user",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID id
    );


    @Operation(
            summary = "Search for a user by name",
            description = "Retrieves a user by their exact name."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    ResponseEntity<UserResponseDTO> searchByName(
            @Parameter(
                    description = "Exact name of the user",
                    example = "John Doe",
                    required = true,
                    in = ParameterIn.QUERY
            )
            String name
    );


    @Operation(
            summary = "Update a user",
            description = "Updates the information of an existing user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "A user with this email already exists")
    })
    ResponseEntity<UserResponseDTO> update(
            @Parameter(
                    description = "UUID of the user to update",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID id,

            @RequestBody(
                    description = "Updated user information",
                    required = true
            )
            UserRequestUpdateDTO requestUpdateDTO
    );

    @Operation(
            summary = "Update user password",
            description = "Updates the password after validating the current password."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid current password or request data"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    ResponseEntity<Void> updatePassword(
            @Parameter(
                    description = "UUID of the user",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID id,

            @RequestBody(
                    description = "Current and new password",
                    required = true
            )
            UserPasswordUpdateDTO requestDTO
    );


    @Operation(
            summary = "Deactivate a user",
            description = "Deactivate an existing user using their UUID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User successfully deactivated"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    ResponseEntity<Void> deactivate(
            @Parameter(
                    description = "UUID of the user to deactivate",
                    required = true,
                    in = ParameterIn.PATH
            )
            UUID id
    );
}

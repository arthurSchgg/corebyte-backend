package com.br.corebyte.controller;

import com.br.corebyte.docs.UserControllerDoc;
import com.br.corebyte.dto.user.UserPasswordUpdateDTO;
import com.br.corebyte.dto.user.UserRequestDTO;
import com.br.corebyte.dto.user.UserRequestUpdateDTO;
import com.br.corebyte.dto.user.UserResponseDTO;
import com.br.corebyte.service.UserService;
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
@RequestMapping("/v1/corebyte-user")
public class UserController implements UserControllerDoc {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @Override
    @PostMapping
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO requestDTO) {

        UserResponseDTO newUser = service.register(requestDTO);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(newUser.id())
                .toUri();

        return ResponseEntity.created(uri).body(newUser);

    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> listAll(@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC)
                                                         Pageable pageable) {

        return ResponseEntity.ok(service.listAll(pageable));

    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> searchById(@Valid @PathVariable UUID id) {

        return ResponseEntity.ok(service.searchById(id));

    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/search")
    public ResponseEntity<UserResponseDTO> searchByName(@RequestParam String name) {

        return ResponseEntity.ok(service.searchByName(name));

    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@Valid @PathVariable UUID id, @Valid @RequestBody UserRequestUpdateDTO requestUpdateDTO) {

        return ResponseEntity.ok(service.update(id, requestUpdateDTO));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable UUID id,
            @Valid @RequestBody UserPasswordUpdateDTO requestDTO) {

        service.updatePassword(id, requestDTO);

        return ResponseEntity.noContent().build();
    }

    @Override
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {

        service.deactivate(id);
        return ResponseEntity.noContent().build();

    }
}

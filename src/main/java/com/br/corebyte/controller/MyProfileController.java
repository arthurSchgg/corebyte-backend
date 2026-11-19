package com.br.corebyte.controller;

import com.br.corebyte.dto.user.UserPasswordUpdateDTO;
import com.br.corebyte.dto.user.UserRequestUpdateDTO;
import com.br.corebyte.dto.user.UserResponseDTO;
import com.br.corebyte.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/v1/me")
@Tag(name = "My Profile", description = "Self-service operations for the authenticated account")
@SecurityRequirement(name = "bearerAuth")
public class MyProfileController {

    private final UserService service;

    public MyProfileController(UserService service) {
        this.service = service;
    }

    private UUID currentUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    @GetMapping
    @Operation(summary = "View my profile")
    public ResponseEntity<UserResponseDTO> getProfile(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.searchById(currentUserId(jwt)));
    }

    @PutMapping
    @Operation(summary = "Update my profile")
    public ResponseEntity<UserResponseDTO> updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserRequestUpdateDTO request) {
        return ResponseEntity.ok(service.update(currentUserId(jwt), request));
    }

    @PatchMapping("/password")
    @Operation(summary = "Change my password and invalidate existing access tokens")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UserPasswordUpdateDTO request) {
        service.updatePassword(currentUserId(jwt), request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Deactivate my account")
    public ResponseEntity<Void> deactivate(@AuthenticationPrincipal Jwt jwt) {
        service.deactivate(currentUserId(jwt));
        return ResponseEntity.noContent().build();
    }
}

package com.br.corebyte.controller;

import com.br.corebyte.dto.auth.*;
import com.br.corebyte.dto.user.LoginRequestDTO;
import com.br.corebyte.dto.user.TokenResponseDTO;
import com.br.corebyte.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/auth")
public class AuthController {

    private final AuthService service;

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request
    ) {
        return ResponseEntity.ok(service.login(request));
    }
}
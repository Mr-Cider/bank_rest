package com.example.bankcards.controller;

import com.example.bankcards.dto.security.JwtResponse;
import com.example.bankcards.dto.security.LoginRequest;
import com.example.bankcards.service.interfaces.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Аутентификация", description = "API для входа в систему")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Вход в систему", description = "Аутентификация пользователя и получение JWT токена")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest loginRequest) {
        log.info("Попытка входа пользователя: {}", loginRequest.getUsername());
        JwtResponse jwtResponse = authService.login(loginRequest);
        log.info("Пользователь {} успешно вошел в систему", loginRequest.getUsername());
        return ResponseEntity.ok(jwtResponse);
    }
}
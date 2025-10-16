package com.example.bankcards.controller.users;

import com.example.bankcards.dto.users.UserDto;
import com.example.bankcards.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Slf4j
@Validated
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Tag(name = "Пользователь", description = "API для работы с профилем пользователя")
public class UserController {
    private final UserService userService;

    @GetMapping("/profile")
    @Operation(
            summary = "Получить профиль текущего пользователя",
            description = "Возвращает информацию о текущем аутентифицированном пользователе",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        String login = authentication.getName();
        log.info("Пользователь {} запросил свой профиль", login);
        UserDto userDto = userService.getUserByLogin(login);
        log.info("Профиль пользователя {} успешно возвращен", login);
        return ResponseEntity.ok(userDto);
    }
}
package com.example.bankcards.controller.users;

import com.example.bankcards.dto.users.NewUserDto;
import com.example.bankcards.dto.users.UpdateUserDto;
import com.example.bankcards.dto.users.UserDto;
import com.example.bankcards.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
@Validated
@RequiredArgsConstructor
@Tag(name = "Администрирование пользователей", description = "API для управления пользователями (только для администраторов)")
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список всех пользователей с возможностью поиска и пагинацией",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<Page<UserDto>> getAllUsers(@PageableDefault Pageable pageable,
                                                     @RequestParam(required = false) String search) {
        log.info("Запрос всех пользователей с поиском: '{}' и пагинацией: {}", search, pageable);
        Page<UserDto> users = userService.getAllUsers(search, pageable);
        log.info("Найдено {} пользователей из {} всего", users.getNumberOfElements(), users.getTotalElements());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает информацию о пользователе по его идентификатору",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<UserDto> getUserById(@PathVariable Long userId) {
        log.info("Запрос пользователя по ID: {}", userId);
        UserDto user = userService.getUserById(userId);
        log.info("Пользователь с ID {} найден: {}", userId, user.getLogin());
        return ResponseEntity.ok(user);
    }

    @PostMapping
    @Operation(
            summary = "Создать нового пользователя",
            description = "Создает нового пользователя в системе",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<UserDto> createUser(@RequestBody NewUserDto newUserDto) {
        log.info("Создание нового пользователя: {}", newUserDto.getLogin());
        UserDto userDto = userService.createUser(newUserDto);
        log.info("Пользователь {} успешно создан с ID: {}", userDto.getLogin(), userDto.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
    }

    @PatchMapping("/update/{userId}")
    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет информацию о пользователе",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<UserDto> updateUser(@PathVariable Long userId, @RequestBody UpdateUserDto updateUserDto) {
        log.info("Обновление пользователя с ID: {}", userId);
        UserDto updatedUser = userService.updateUser(userId, updateUserDto);
        log.info("Пользователь с ID {} успешно обновлен", userId);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{userId}")
    @Operation(
            summary = "Назначить администратором",
            description = "Назначает пользователя администратором системы",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<UserDto> updateUserToAdmin(@PathVariable Long userId) {
        log.info("Назначение пользователя с ID: {} администратором", userId);
        UserDto updatedUser = userService.updateUserToAdmin(userId);
        log.info("Пользователь с ID {} теперь администратор", userId);
        return ResponseEntity.ok(updatedUser);
    }
}
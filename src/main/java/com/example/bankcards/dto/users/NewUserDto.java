package com.example.bankcards.dto.users;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO для создания нового пользователя")
public class NewUserDto {

    @Schema(description = "Логин пользователя (5-50 символов)", example = "ivanov", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(min = 5, max = 50)
    private String login;

    @Schema(description = "Пароль пользователя (5-100 символов)", example = "password123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(min = 5, max = 100)
    private String password;

    @Schema(description = "Имя пользователя (1-50 символов)", example = "Иван", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(min = 1, max = 50)
    private String firstName;

    @Schema(description = "Фамилия пользователя (1-50 символов)", example = "Иванов", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(min = 1, max = 50)
    private String lastName;

    @Schema(description = "Роль пользователя", example = "USER", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"USER", "ADMIN"})
    @NotBlank
    private String role;
}
package com.example.bankcards.dto.users;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "DTO для обновления информации о пользователе")
public class UpdateUserDto {

    @Schema(description = "Новый логин пользователя", example = "new_ivanov")
    private String login;

    @Schema(description = "Новый пароль пользователя", example = "newpassword123")
    private String password;

    @Schema(description = "Новое имя пользователя", example = "Петр")
    private String firstName;

    @Schema(description = "Новая фамилия пользователя", example = "Петров")
    private String lastName;
}
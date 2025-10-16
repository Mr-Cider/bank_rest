package com.example.bankcards.dto.cards;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "DTO для создания новой банковской карты")
public class NewCardDto {
    @Schema(description = "Идентификатор пользователя-владельца", example = "123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "User ID is required")
    private Long userId;

    @Schema(description = "Срок действия карты (должен быть в будущем)", example = "2025-12-31T23:59:59.000Z", requiredMode = Schema.RequiredMode.REQUIRED)
    @Future(message = "Validity period must be in the future")
    @NotNull(message = "Validity period is required")
    private Date validityPeriod;

    @Schema(description = "Начальный баланс карты", example = "0.00")
    @PositiveOrZero(message = "Balance cannot be negative")
    private BigDecimal balance;

    @Schema(description = "Статус карты", example = "ACTIVE", allowableValues = {"ACTIVE", "BLOCKED"})
    private String status;
}
package com.example.bankcards.dto.cards;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "DTO для обновления информации о банковской карте")
public class UpdateCardDto {
    @Schema(description = "Новый срок действия карты", example = "2026-12-31T23:59:59.000Z")
    @Future(message = "Срок действия должен быть в будущем")
    private Date validityPeriod;

    @Schema(description = "Новый баланс карты", example = "1500.75")
    @PositiveOrZero(message = "Баланс не может быть отрицательным")
    private BigDecimal balance;

    @Schema(description = "Новый статус карты", example = "BLOCKED", allowableValues = {"ACTIVE", "BLOCKED", "EXPIRED"})
    private String status;
}
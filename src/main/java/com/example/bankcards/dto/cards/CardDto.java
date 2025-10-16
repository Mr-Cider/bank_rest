package com.example.bankcards.dto.cards;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "DTO для представления банковской карты")
public class CardDto {
    @Schema(description = "Идентификатор карты", example = "1")
    private Long id;

    @Schema(description = "Маскированный номер карты", example = "****3456")
    private String maskedNumber;

    @Schema(description = "Идентификатор владельца карты", example = "123")
    private Long userId;

    @Schema(description = "Имя владельца карты", example = "Иван")
    private String userFirstName;

    @Schema(description = "Фамилия владельца карты", example = "Иванов")
    private String userLastName;

    @Schema(description = "Срок действия карты", example = "2025-12-31T23:59:59.000Z")
    private Date validityPeriod;

    @Schema(description = "Статус карты", example = "ACTIVE", allowableValues = {"ACTIVE", "BLOCKED", "EXPIRED"})
    private String status;

    @Schema(description = "Баланс карты", example = "1000.50")
    private BigDecimal balance;
}
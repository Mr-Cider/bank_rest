package com.example.bankcards.dto.transfers;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO ответа с информацией о переводе")
public class TransferResponseDto {
    @Schema(description = "Идентификатор перевода", example = "1")
    private Long id;

    @Schema(description = "Маскированный номер карты отправителя", example = "****3456")
    private String fromCardMasked;

    @Schema(description = "Маскированный номер карты получателя", example = "****4321")
    private String toCardMasked;

    @Schema(description = "Сумма перевода", example = "100.50")
    private BigDecimal amount;

    @Schema(description = "Статус перевода", example = "SUCCESS", allowableValues = {"SUCCESS", "FAILED", "PENDING"})
    private String status;

    @Schema(description = "Дата и время создания перевода", example = "2024-01-15T14:30:00")
    private LocalDateTime createdAt;
}
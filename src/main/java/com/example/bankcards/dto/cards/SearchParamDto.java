package com.example.bankcards.dto.cards;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Pageable;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO для параметров поиска карт")
public class SearchParamDto {
    @Schema(description = "Идентификатор пользователя для фильтрации", example = "123")
    private Long id;

    @Schema(description = "Фильтр по дате окончания срока действия", example = "2025-12-31T23:59:59.000Z")
    private Date validBefore;

    @Schema(description = "Фильтр по статусу карты", example = "ACTIVE", allowableValues = {"ACTIVE", "BLOCKED", "EXPIRED"})
    private String status;

    @Schema(description = "Параметры пагинации", hidden = true)
    Pageable pageable;
}
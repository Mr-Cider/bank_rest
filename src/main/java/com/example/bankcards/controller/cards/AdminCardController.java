package com.example.bankcards.controller.cards;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.dto.cards.NewCardDto;
import com.example.bankcards.dto.cards.SearchParamDto;
import com.example.bankcards.dto.cards.UpdateCardDto;
import com.example.bankcards.service.interfaces.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/admin/cards")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
@Validated
@RequiredArgsConstructor
@Tag(name = "Администрирование карт", description = "API для управления картами (только для администраторов)")
public class AdminCardController {

    private final CardService cardService;

    @GetMapping
    @Operation(
            summary = "Получить все карты",
            description = "Возвращает список всех карт с фильтрацией по пользователю, дате и статусу",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<List<CardDto>> getAllCards(@RequestParam(required = false) Long userId,
                                                     @RequestParam(required = false) Date validBefore,
                                                     @RequestParam(required = false) String status,
                                                     @PageableDefault Pageable pageable) {
        log.info("Запрос всех карт с фильтрами: userId={}, validBefore={}, status={}",
                userId, validBefore, status);

        SearchParamDto searchParamDto = SearchParamDto.builder()
                .id(userId)
                .validBefore(validBefore)
                .status(status)
                .pageable(pageable)
                .build();

        List<CardDto> cards = cardService.getAllCards(searchParamDto);
        log.info("Найдено {} карт", cards.size());
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{cardId}")
    @Operation(
            summary = "Получить карту по ID",
            description = "Возвращает информацию о карте по её идентификатору",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<CardDto> getCardById(@PathVariable Long cardId) {
        log.info("Запрос карты по ID: {}", cardId);
        CardDto card = cardService.getCardById(cardId);
        log.info("Карта с ID {} найдена", cardId);
        return ResponseEntity.ok(card);
    }

    @PostMapping
    @Operation(
            summary = "Создать новую карту",
            description = "Создает новую банковскую карту для пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<CardDto> createCard(@RequestBody @Valid NewCardDto newCardDto) {
        log.info("Создание новой карты для пользователя с ID: {}", newCardDto.getUserId());
        CardDto createdCard = cardService.createCard(newCardDto);
        log.info("Карта успешно создана с ID: {}", createdCard.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCard);
    }

    @PutMapping("/{cardId}")
    @Operation(
            summary = "Обновить карту",
            description = "Обновляет информацию о карте",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<CardDto> updateCard(@PathVariable Long cardId,
                                              @RequestBody @Valid UpdateCardDto updateCardDto) {
        log.info("Обновление карты с ID: {}", cardId);
        CardDto updatedCard = cardService.updateCard(cardId, updateCardDto);
        log.info("Карта с ID {} успешно обновлена", cardId);
        return ResponseEntity.ok(updatedCard);
    }

    @PatchMapping("/{cardId}/status")
    @Operation(
            summary = "Обновить статус карты",
            description = "Изменяет статус карты (ACTIVE, BLOCKED, EXPIRED)",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<CardDto> updateCardStatus(@PathVariable Long cardId,
                                                    @NotNull @RequestParam String newStatus) {
        log.info("Обновление статуса карты с ID: {} на новый статус: {}", cardId, newStatus);
        CardDto updatedCard = cardService.updateCardStatus(cardId, newStatus);
        log.info("Статус карты с ID {} успешно изменен на {}", cardId, newStatus);
        return ResponseEntity.ok(updatedCard);
    }

    @PatchMapping("/{cardId}/balance")
    @Operation(
            summary = "Обновить баланс карты",
            description = "Изменяет баланс карты на указанную сумму",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<CardDto> updateBalance(@PathVariable Long cardId,
                                                 @PositiveOrZero @RequestParam BigDecimal balance) {
        log.info("Обновление баланса карты с ID: {} на сумму: {}", cardId, balance);
        CardDto updatedCard = cardService.updateBalance(cardId, balance);
        log.info("Баланс карты с ID {} успешно обновлен на {}", cardId, balance);
        return ResponseEntity.ok(updatedCard);
    }
}
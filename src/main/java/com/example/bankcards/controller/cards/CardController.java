package com.example.bankcards.controller.cards;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.service.interfaces.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@Slf4j
@Validated
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Tag(name = "Карты", description = "API для работы с картами пользователя")
public class CardController {
    private final CardService cardService;

    @PostMapping("/{cardId}/block")
    @Operation(
            summary = "Заблокировать карту",
            description = "Блокировка карты по её идентификатору",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<Void> requestBlock(@PathVariable Long cardId, Authentication authentication) {
        String username = authentication.getName();
        log.info("Пользователь {} запросил блокировку карты с ID: {}", username, cardId);
        cardService.requestBlock(cardId);
        log.info("Карта с ID {} заблокирована по запросу пользователя {}", cardId, username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my")
    @Operation(
            summary = "Получить мои карты",
            description = "Возвращает список всех карт текущего пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<List<CardDto>> getMyCards(Authentication authentication) {
        String username = authentication.getName();
        log.info("Пользователь {} запросил список своих карт", username);
        List<CardDto> cards = cardService.getMyCards(username);
        log.info("Пользователю {} возвращено {} карт", username, cards.size());
        return ResponseEntity.ok(cards);
    }
}
package com.example.bankcards.controller.transfers;

import com.example.bankcards.dto.transfers.TransferRequestDto;
import com.example.bankcards.dto.transfers.TransferResponseDto;
import com.example.bankcards.service.interfaces.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@Slf4j
@Validated
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Tag(name = "Переводы", description = "API для работы с переводами между картами")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @Operation(
            summary = "Создать перевод между картами",
            description = "Выполняет перевод денежных средств между картами текущего пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<TransferResponseDto> transferBetweenMyCards(
            @RequestBody @Valid TransferRequestDto transferRequest,
            Authentication authentication) {

        String currentUsername = authentication.getName();
        log.info("Пользователь {} инициирует перевод между картами: с {} на {} сумму {}",
                currentUsername, transferRequest.getFromCardNumber(),
                transferRequest.getToCardNumber(), transferRequest.getAmount());

        TransferResponseDto result = transferService.transferBetweenUserCards(transferRequest, currentUsername);

        log.info("Перевод пользователя {} выполнен успешно. ID перевода: {}",
                currentUsername, result.getId());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/my")
    @Operation(
            summary = "Получить историю моих переводов",
            description = "Возвращает историю переводов текущего пользователя с пагинацией",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<Page<TransferResponseDto>> getMyTransferHistory(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication) {

        String currentUsername = authentication.getName();
        log.info("Пользователь {} запросил историю своих переводов", currentUsername);

        Page<TransferResponseDto> history = transferService.getUserTransferHistoryByUsername(currentUsername, pageable);

        log.info("Пользователю {} возвращено {} переводов из {} всего",
                currentUsername, history.getNumberOfElements(), history.getTotalElements());
        return ResponseEntity.ok(history);
    }
}
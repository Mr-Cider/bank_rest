package com.example.bankcards.controller.transfers;

import com.example.bankcards.dto.transfers.TransferResponseDto;
import com.example.bankcards.service.interfaces.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/transfers")
@PreAuthorize("hasRole('ADMIN')")
@Validated
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Администрирование переводов", description = "API для управления переводами (только для администраторов)")
public class AdminTransferController {

    private final TransferService transferService;

    @GetMapping
    @Operation(
            summary = "Получить все переводы",
            description = "Возвращает список всех переводов в системе с пагинацией",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<Page<TransferResponseDto>> getAllTransfers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("Запрос всех переводов с пагинацией: {}", pageable);
        Page<TransferResponseDto> transfers = transferService.getAllTransfers(pageable);
        log.info("Найдено {} переводов из {} всего", transfers.getNumberOfElements(), transfers.getTotalElements());
        return ResponseEntity.ok(transfers);
    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "Получить переводы пользователя",
            description = "Возвращает историю переводов конкретного пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<Page<TransferResponseDto>> getUserTransfers(
            @PathVariable Long userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("Запрос переводов пользователя с ID: {} с пагинацией: {}", userId, pageable);
        Page<TransferResponseDto> transfers = transferService.getUserTransferHistoryByUserId(userId, pageable);
        log.info("Найдено {} переводов пользователя с ID {}", transfers.getNumberOfElements(), userId);
        return ResponseEntity.ok(transfers);
    }
}
package com.example.bankcards.service.interfaces;

import com.example.bankcards.dto.transfers.TransferRequestDto;
import com.example.bankcards.dto.transfers.TransferResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransferService {

    TransferResponseDto transferBetweenUserCards(TransferRequestDto request, String username);

    Page<TransferResponseDto> getUserTransferHistoryByUsername(String username, Pageable pageable);

    Page<TransferResponseDto> getUserTransferHistoryByUserId(Long userId, Pageable pageable);

    Page<TransferResponseDto> getAllTransfers(Pageable pageable);
}
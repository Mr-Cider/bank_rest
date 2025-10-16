package com.example.bankcards.service;

import com.example.bankcards.dto.transfers.TransferRequestDto;
import com.example.bankcards.dto.transfers.TransferResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardSearchIndex;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.TransferException;
import com.example.bankcards.mapper.TransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardSearchIndexRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.implementations.TransferServiceImpl;
import com.example.bankcards.util.CardDataEncryptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransferMapper transferMapper;

    @Mock
    private CardDataEncryptor cardDataEncryptor;

    @Mock
    private CardSearchIndexRepository searchIndexRepository;

    @InjectMocks
    private TransferServiceImpl transferService;

    private User user;
    private Card fromCard;
    private Card toCard;
    private TransferRequestDto request;
    private TransferResponseDto responseDto;
    private Transfer transfer;
    private String username;
    private CardSearchIndex fromIndex;
    private CardSearchIndex toIndex;

    @BeforeEach
    void setUp() {
        username = "testuser";

        user = new User();
        user.setId(1L);
        user.setLogin(username);

        fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setBalance(new BigDecimal("500.00"));
        fromCard.setStatus(Card.Status.ACTIVE);
        fromCard.setValidityPeriod(getFutureDate());

        toCard = new Card();
        toCard.setId(2L);
        toCard.setBalance(new BigDecimal("200.00"));
        toCard.setStatus(Card.Status.ACTIVE);
        toCard.setValidityPeriod(getFutureDate());

        request = new TransferRequestDto();
        request.setFromCardNumber("1234567890123456");
        request.setToCardNumber("6543210987654321");
        request.setAmount(new BigDecimal("100.00"));

        responseDto = new TransferResponseDto(1L, "****3456", "****4321",
                new BigDecimal("100.00"), "SUCCESS", LocalDateTime.now());
        transfer = new Transfer();

        fromIndex = new CardSearchIndex(1L, "hash1");
        toIndex = new CardSearchIndex(2L, "hash2");
    }

    @Test
    @DisplayName("transferBetweenUserCards - Should execute successful transfer between user cards")
    void transferBetweenUserCards_ShouldExecuteSuccessfulTransfer() {
        when(userRepository.findByLogin(username)).thenReturn(Optional.of(user));
        when(cardDataEncryptor.generateSearchHash("1234567890123456")).thenReturn("hash1");
        when(cardDataEncryptor.generateSearchHash("6543210987654321")).thenReturn("hash2");
        when(searchIndexRepository.findByNumberHashAndUserId("hash1", 1L)).thenReturn(Optional.of(fromIndex));
        when(searchIndexRepository.findByNumberHashAndUserId("hash2", 1L)).thenReturn(Optional.of(toIndex));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transferRepository.save(any(Transfer.class))).thenReturn(transfer);
        when(transferMapper.toResponseDto(transfer)).thenReturn(responseDto);

        TransferResponseDto result = transferService.transferBetweenUserCards(request, username);

        assertNotNull(result);
        assertEquals(new BigDecimal("400.00"), fromCard.getBalance());
        assertEquals(new BigDecimal("300.00"), toCard.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
        verify(transferRepository).save(any(Transfer.class));
    }

    @Test
    @DisplayName("transferBetweenUserCards - Should throw NotFoundException when user not found")
    void transferBetweenUserCards_WhenUserNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findByLogin(username)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transferService.transferBetweenUserCards(request, username));
        verify(userRepository).findByLogin(username);
        verifyNoInteractions(cardRepository, transferRepository);
    }

    @Test
    @DisplayName("transferBetweenUserCards - Should throw NotFoundException when card not found")
    void transferBetweenUserCards_WhenCardNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findByLogin(username)).thenReturn(Optional.of(user));
        when(cardDataEncryptor.generateSearchHash("1234567890123456")).thenReturn("hash1");
        when(searchIndexRepository.findByNumberHashAndUserId("hash1", 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transferService.transferBetweenUserCards(request, username));
        verify(searchIndexRepository).findByNumberHashAndUserId("hash1", 1L);
    }

    @Test
    @DisplayName("transferBetweenUserCards - Should throw TransferException when insufficient balance")
    void transferBetweenUserCards_WhenInsufficientBalance_ShouldThrowTransferException() {
        request.setAmount(new BigDecimal("1000.00"));

        when(userRepository.findByLogin(username)).thenReturn(Optional.of(user));
        when(cardDataEncryptor.generateSearchHash("1234567890123456")).thenReturn("hash1");
        when(cardDataEncryptor.generateSearchHash("6543210987654321")).thenReturn("hash2");
        when(searchIndexRepository.findByNumberHashAndUserId("hash1", 1L)).thenReturn(Optional.of(fromIndex));
        when(searchIndexRepository.findByNumberHashAndUserId("hash2", 1L)).thenReturn(Optional.of(toIndex));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        assertThrows(TransferException.class, () -> transferService.transferBetweenUserCards(request, username));
    }

    @Test
    @DisplayName("getUserTransferHistoryByUsername - Should return paginated transfer history for user")
    void getUserTransferHistoryByUsername_ShouldReturnTransferHistory() {
        Pageable pageable = Pageable.unpaged();
        Page<Transfer> transferPage = new PageImpl<>(List.of(transfer));

        when(userRepository.findByLogin(username)).thenReturn(Optional.of(user));
        when(transferRepository.findByUsername(username, pageable)).thenReturn(transferPage);
        when(transferMapper.toResponseDto(transfer)).thenReturn(responseDto);

        Page<TransferResponseDto> result = transferService.getUserTransferHistoryByUsername(username, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(transferRepository).findByUsername(username, pageable);
        verify(transferMapper).toResponseDto(transfer);
    }

    @Test
    @DisplayName("getAllTransfers - Should return paginated list of all transfers")
    void getAllTransfers_ShouldReturnAllTransfers() {
        Pageable pageable = Pageable.unpaged();
        Page<Transfer> transferPage = new PageImpl<>(List.of(transfer));

        when(transferRepository.findAll(pageable)).thenReturn(transferPage);
        when(transferMapper.toResponseDto(transfer)).thenReturn(responseDto);

        Page<TransferResponseDto> result = transferService.getAllTransfers(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(transferRepository).findAll(pageable);
        verify(transferMapper).toResponseDto(transfer);
    }

    private Date getFutureDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 1);
        return calendar.getTime();
    }

    private Date getPastDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -1);
        return calendar.getTime();
    }
}
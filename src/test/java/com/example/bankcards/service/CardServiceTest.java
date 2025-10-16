package com.example.bankcards.service;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.dto.cards.NewCardDto;
import com.example.bankcards.dto.cards.SearchParamDto;
import com.example.bankcards.dto.cards.UpdateCardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardSearchIndex;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.IncorrectBalanceException;
import com.example.bankcards.exception.InvalidStatusException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardSearchIndexRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.implementations.CardServiceImpl;
import com.example.bankcards.util.CardDataEncryptor;
import com.example.bankcards.util.CardNumberGenerator;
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
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardSearchIndexRepository searchIndexRepository;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private CardNumberGenerator cardNumberGenerator;

    @Mock
    private CardDataEncryptor cardDataEncryptor;

    @InjectMocks
    private CardServiceImpl cardService;

    private User user;
    private Card card;
    private CardDto cardDto;
    private NewCardDto newCardDto;
    private UpdateCardDto updateCardDto;
    private Long cardId;
    private String username;

    @BeforeEach
    void setUp() {
        cardId = 1L;
        username = "testuser";

        user = new User();
        user.setId(1L);
        user.setLogin(username);

        card = new Card();
        card.setId(cardId);
        card.setNumber("encrypted_number");
        card.setBalance(new BigDecimal("100.00"));
        card.setStatus(Card.Status.ACTIVE);

        cardDto = new CardDto();
        cardDto.setId(cardId);
        cardDto.setMaskedNumber("****3456");
        cardDto.setUserId(1L);
        cardDto.setUserFirstName("John");
        cardDto.setUserLastName("Doe");
        cardDto.setValidityPeriod(getFutureDate());
        cardDto.setStatus("ACTIVE");
        cardDto.setBalance(new BigDecimal("100.00"));

        newCardDto = new NewCardDto();
        newCardDto.setUserId(1L);
        newCardDto.setValidityPeriod(getFutureDate());
        newCardDto.setBalance(new BigDecimal("100.00"));

        updateCardDto = new UpdateCardDto();
        updateCardDto.setValidityPeriod(getFutureDate());
        updateCardDto.setBalance(new BigDecimal("200.00"));
        updateCardDto.setStatus("ACTIVE");
    }

    @Test
    @DisplayName("createCard - Should create card successfully with encrypted number")
    void createCard_ShouldCreateCardSuccessfully() {
        Card savedCard = new Card();
        savedCard.setId(cardId);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cardNumberGenerator.generateUniqueCardNumber()).thenReturn("1234567890123456");
        when(cardMapper.toCard(newCardDto)).thenReturn(card);
        when(cardDataEncryptor.encrypt("1234567890123456")).thenReturn("encrypted_number");
        when(cardRepository.save(card)).thenReturn(savedCard);
        when(cardDataEncryptor.generateSearchHash("1234567890123456")).thenReturn("number_hash");
        when(cardMapper.toCardDto(savedCard)).thenReturn(cardDto);

        CardDto result = cardService.createCard(newCardDto);

        // Then
        assertNotNull(result);
        verify(cardRepository).save(card);
        verify(searchIndexRepository).save(any(CardSearchIndex.class));
        assertEquals("encrypted_number", card.getNumber());
    }

    @Test
    @DisplayName("createCard - Should throw NotFoundException when user not found")
    void createCard_WhenUserNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.createCard(newCardDto));
        verify(userRepository).findById(1L);
        verifyNoInteractions(cardRepository);
    }

    @Test
    @DisplayName("getCardById - Should return card DTO when card exists")
    void getCardById_WhenCardExists_ShouldReturnCardDto() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardMapper.toCardDto(card)).thenReturn(cardDto);
        when(cardDataEncryptor.createMaskedNumber("encrypted_number")).thenReturn("****3456");

        CardDto result = cardService.getCardById(cardId);

        assertNotNull(result);
        assertEquals(cardId, result.getId());
        assertEquals("****3456", result.getMaskedNumber());
        verify(cardRepository).findById(cardId);
        verify(cardMapper).toCardDto(card);
        verify(cardDataEncryptor).createMaskedNumber("encrypted_number");
    }

    @Test
    @DisplayName("getCardById - Should throw NotFoundException when card not found")
    void getCardById_WhenCardNotFound_ShouldThrowNotFoundException() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.getCardById(cardId));
        verify(cardRepository).findById(cardId);
        verifyNoInteractions(cardMapper);
    }

    @Test
    @DisplayName("updateCard - Should update and return updated card DTO")
    void updateCard_ShouldUpdateAndReturnCardDto() {
        Card updatedCard = new Card();

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        doNothing().when(cardMapper).updateCardFromDto(updateCardDto, card);
        when(cardRepository.save(card)).thenReturn(updatedCard);
        when(cardMapper.toCardDto(updatedCard)).thenReturn(cardDto);

        CardDto result = cardService.updateCard(cardId, updateCardDto);

        assertNotNull(result);
        verify(cardRepository).findById(cardId);
        verify(cardMapper).updateCardFromDto(updateCardDto, card);
        verify(cardRepository).save(card);
        verify(cardMapper).toCardDto(updatedCard);
    }

    @Test
    @DisplayName("updateCardStatus - Should update card status with valid status")
    void updateCardStatus_WithValidStatus_ShouldUpdateStatus() {
        String newStatus = "active";
        Card updatedCard = new Card();

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(updatedCard);
        when(cardMapper.toCardDto(updatedCard)).thenReturn(cardDto);

        CardDto result = cardService.updateCardStatus(cardId, newStatus);

        assertNotNull(result);
        assertEquals(Card.Status.ACTIVE, card.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    @DisplayName("updateCardStatus - Should throw InvalidStatusException with invalid status")
    void updateCardStatus_WithInvalidStatus_ShouldThrowInvalidStatusException() {
        String newStatus = "invalid_status";

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        assertThrows(InvalidStatusException.class, () -> cardService.updateCardStatus(cardId, newStatus));
        verify(cardRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateBalance - Should update balance with positive amount")
    void updateBalance_WithPositiveBalance_ShouldUpdateBalance() {
        BigDecimal newBalance = new BigDecimal("500.00");
        Card updatedCard = new Card();

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(updatedCard);
        when(cardMapper.toCardDto(updatedCard)).thenReturn(cardDto);

        CardDto result = cardService.updateBalance(cardId, newBalance);

        assertNotNull(result);
        assertEquals(newBalance, card.getBalance());
        verify(cardRepository).save(card);
    }

    @Test
    @DisplayName("updateBalance - Should throw IncorrectBalanceException with negative balance")
    void updateBalance_WithNegativeBalance_ShouldThrowIncorrectBalanceException() {
        BigDecimal newBalance = new BigDecimal("-100.00");

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        assertThrows(IncorrectBalanceException.class, () -> cardService.updateBalance(cardId, newBalance));
        verify(cardRepository, never()).save(any());
    }

    @Test
    @DisplayName("requestBlock - Should set card status to BLOCKED")
    void requestBlock_ShouldSetCardStatusToBlocked() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);

        cardService.requestBlock(cardId);

        assertEquals(Card.Status.BLOCKED, card.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    @DisplayName("getMyCards - Should return user's cards list")
    void getMyCards_ShouldReturnUserCards() {
        List<Card> cards = List.of(card);

        when(userRepository.findByLogin(username)).thenReturn(Optional.of(user));
        when(cardRepository.findByUser(user)).thenReturn(cards);
        when(cardMapper.toCardDto(card)).thenReturn(cardDto);
        when(cardDataEncryptor.createMaskedNumber("encrypted_number")).thenReturn("****3456");

        List<CardDto> result = cardService.getMyCards(username);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(cardId, result.get(0).getId());
        verify(cardRepository).findByUser(user);
        verify(cardDataEncryptor).createMaskedNumber("encrypted_number");
    }

    @Test
    @DisplayName("getAllCards - Should return filtered cards based on search parameters")
    void getAllCards_ShouldReturnFilteredCards() {
        SearchParamDto searchParamDto = new SearchParamDto();
        searchParamDto.setPageable(Pageable.unpaged());
        Page<Card> cardPage = new PageImpl<>(List.of(card));

        when(cardRepository.findBySearchParams(any(), any(), any(), any())).thenReturn(cardPage);
        when(cardMapper.toCardDto(card)).thenReturn(cardDto);
        when(cardDataEncryptor.createMaskedNumber("encrypted_number")).thenReturn("****3456");

        List<CardDto> result = cardService.getAllCards(searchParamDto);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(cardRepository).findBySearchParams(any(), any(), any(), any());
        verify(cardDataEncryptor).createMaskedNumber("encrypted_number");
    }

    private Date getFutureDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 1);
        return calendar.getTime();
    }
}
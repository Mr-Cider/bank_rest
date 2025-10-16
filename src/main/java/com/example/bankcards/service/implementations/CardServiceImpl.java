package com.example.bankcards.service.implementations;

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
import com.example.bankcards.service.interfaces.CardService;
import com.example.bankcards.util.CardDataEncryptor;
import com.example.bankcards.util.CardNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardSearchIndexRepository searchIndexRepository;
    private final CardMapper cardMapper;
    private final CardNumberGenerator cardNumberGenerator;
    private final CardDataEncryptor cardDataEncryptor;

    @Transactional
    public CardDto createCard(NewCardDto newCardDto) {
        User user = userRepository.findById(newCardDto.getUserId())
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        String cardNumber = cardNumberGenerator.generateUniqueCardNumber();
        Card card = cardMapper.toCard(newCardDto);

        String encryptedNumber = cardDataEncryptor.encrypt(cardNumber);
        card.setNumber(encryptedNumber);

        Card savedCard = cardRepository.save(card);

        String numberHash = cardDataEncryptor.generateSearchHash(cardNumber);
        CardSearchIndex searchIndex = new CardSearchIndex(savedCard.getId(), numberHash);
        searchIndexRepository.save(searchIndex);

        return cardMapper.toCardDto(savedCard);
    }

    @Override
    public List<CardDto> getAllCards(SearchParamDto searchParamDto) {
        Page<Card> cards = cardRepository.findBySearchParams(
                searchParamDto.getId(),
                searchParamDto.getValidBefore(),
                searchParamDto.getStatus(),
                searchParamDto.getPageable()
        );
        return cards.stream()
                .map(card -> {
                    CardDto cardDto = cardMapper.toCardDto(card);
                    String maskedNumber = cardDataEncryptor.createMaskedNumber(card.getNumber());
                    cardDto.setMaskedNumber(maskedNumber);
                    return cardDto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public CardDto getCardById(Long cardId) {
        Card card = getCardOrThrow(cardId);
        CardDto cardDto = cardMapper.toCardDto(card);

        String maskedNumber = cardDataEncryptor.createMaskedNumber(card.getNumber());
        cardDto.setMaskedNumber(maskedNumber);

        return cardDto;
    }

    @Transactional
    @Override
    public CardDto updateCard(Long cardId, UpdateCardDto updateCardDto) {
        Card card = getCardOrThrow(cardId);
        cardMapper.updateCardFromDto(updateCardDto, card);
        Card updatedCard = cardRepository.save(card);
        return cardMapper.toCardDto(updatedCard);
    }

    @Transactional
    @Override
    public CardDto updateCardStatus(Long cardId, String newStatus) {
        Card card = getCardOrThrow(cardId);
        try {
            Card.Status status = Card.Status.valueOf(newStatus.toUpperCase());
            card.setStatus(status);
            Card updatedCard = cardRepository.save(card);
            return cardMapper.toCardDto(updatedCard);
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException("Некорректный статус: " + newStatus);
        }
    }

    @Transactional
    @Override
    public CardDto updateBalance(Long cardId, BigDecimal newBalance) {
        Card card = getCardOrThrow(cardId);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IncorrectBalanceException("Баланс не может быть отрицательным");
        }

        card.setBalance(newBalance);
        Card updatedCard = cardRepository.save(card);
        return cardMapper.toCardDto(updatedCard);
    }

    @Transactional
    @Override
    public void requestBlock(Long cardId) {
        Card card = getCardOrThrow(cardId);
        card.setStatus(Card.Status.BLOCKED);
        cardRepository.save(card);
    }

    @Override
    public List<CardDto> getMyCards(String username) {
        User user = userRepository.findByLogin(username)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        List<Card> cards = cardRepository.findByUser(user);
        return cards.stream()
                .map(card -> {
                    CardDto cardDto = cardMapper.toCardDto(card);
                    String maskedNumber = cardDataEncryptor.createMaskedNumber(card.getNumber());
                    cardDto.setMaskedNumber(maskedNumber);
                    return cardDto;
                })
                .collect(Collectors.toList());
    }


    private Card getCardOrThrow(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Карта с id " + cardId + " не найдена"));
    }
}
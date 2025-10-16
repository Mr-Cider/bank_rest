package com.example.bankcards.service.interfaces;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.dto.cards.NewCardDto;
import com.example.bankcards.dto.cards.SearchParamDto;
import com.example.bankcards.dto.cards.UpdateCardDto;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {

    List<CardDto> getAllCards(SearchParamDto searchParamDto);

    CardDto getCardById(Long cardId);

    CardDto createCard(NewCardDto newCardDto);

    CardDto updateCard(Long cardId, UpdateCardDto updateCardDto);

    CardDto updateCardStatus(Long cardId, String newStatus);

    CardDto updateBalance(Long cardId, BigDecimal newBalance);

    void requestBlock(Long cardId);

    List<CardDto> getMyCards(String username);
}

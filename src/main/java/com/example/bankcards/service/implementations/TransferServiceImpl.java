package com.example.bankcards.service.implementations;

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
import com.example.bankcards.service.interfaces.TransferService;
import com.example.bankcards.util.CardDataEncryptor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final TransferMapper transferMapper;
    private final CardDataEncryptor cardDataEncryptor;
    private final CardSearchIndexRepository searchIndexRepository;

    @Transactional
    @Override
    public TransferResponseDto transferBetweenUserCards(TransferRequestDto request, String username) {
        User user = getUserByLoginOrThrow(username);

        Card fromCard = getCardByNumberAndUserOrThrow(request.getFromCardNumber(), user);
        Card toCard = getCardByNumberAndUserOrThrow(request.getToCardNumber(), user);

        validateTransfer(fromCard, toCard, request.getAmount());
        return executeTransfer(fromCard, toCard, request.getAmount());
    }

    private Card getCardByNumberAndUserOrThrow(String cardNumber, User user) {
        String numberHash = cardDataEncryptor.generateSearchHash(cardNumber);

        CardSearchIndex searchIndex = searchIndexRepository.findByNumberHashAndUserId(numberHash, user.getId())
                .orElseThrow(() -> new NotFoundException("Карта не найдена или не принадлежит пользователю"));

        return cardRepository.findById(searchIndex.getCardId())
                .orElseThrow(() -> new NotFoundException("Карта не найдена"));
    }

    @Override
    public Page<TransferResponseDto> getUserTransferHistoryByUsername(String username, Pageable pageable) {
        getUserByLoginOrThrow(username);

        Page<Transfer> transfers = transferRepository.findByUsername(username, pageable);
        return transfers.map(transferMapper::toResponseDto);
    }

    @Override
    public Page<TransferResponseDto> getUserTransferHistoryByUserId(Long userId, Pageable pageable) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));

        Page<Transfer> transfers = transferRepository.findByUserId(userId, pageable);
        return transfers.map(transferMapper::toResponseDto);
    }

    @Override
    public Page<TransferResponseDto> getAllTransfers(Pageable pageable) {
        Page<Transfer> transfers = transferRepository.findAll(pageable);
        return transfers.map(transferMapper::toResponseDto);
    }


    private User getUserByLoginOrThrow(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }

    private void validateTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        validateCardActive(fromCard, "Source");
        validateCardActive(toCard, "Destination");
        validateCardNotExpired(fromCard, "Source");
        validateCardNotExpired(toCard, "Destination");
        validateSufficientBalance(fromCard, amount);
        validateDifferentCards(fromCard, toCard);
    }

    private void validateCardActive(Card card, String cardType) {
        if (card.getStatus() != Card.Status.ACTIVE) {
            throw new TransferException("Карта " + cardType + " не активирована");
        }
    }

    private void validateCardNotExpired(Card card, String cardType) {
        if (card.getValidityPeriod().before(new Date())) {
            throw new TransferException("У карты" + cardType + " истёк срок действия");
        }
    }

    private void validateSufficientBalance(Card fromCard, BigDecimal amount) {
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new TransferException("Недостаточно средств");
        }
    }

    private void validateDifferentCards(Card fromCard, Card toCard) {
        if (fromCard.getId().equals(toCard.getId())) {
            throw new TransferException("Невозможно перевести средства на одну и ту же карту");
        }
    }

    private TransferResponseDto executeTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        try {
            fromCard.setBalance(fromCard.getBalance().subtract(amount));
            cardRepository.save(fromCard);

            toCard.setBalance(toCard.getBalance().add(amount));
            cardRepository.save(toCard);

            Transfer transfer = new Transfer(fromCard, toCard, amount, Transfer.TransferStatus.SUCCESS);
            Transfer savedTransfer = transferRepository.save(transfer);

            return transferMapper.toResponseDto(savedTransfer);

        } catch (Exception e) {
            Transfer failedTransfer = new Transfer(fromCard, toCard, amount, Transfer.TransferStatus.FAILED);
            transferRepository.save(failedTransfer);

            throw new TransferException("Transfer failed: " + e.getMessage());
        }
    }
}
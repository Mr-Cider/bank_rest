package com.example.bankcards.util;

import com.example.bankcards.repository.CardSearchIndexRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@RequiredArgsConstructor
public class CardNumberGenerator {

    private static final String BIN = "4276";
    private final CardSearchIndexRepository searchIndexRepository;
    private final CardDataEncryptor cardDataEncryptor;
    private final Random random = new Random();

    public String generateUniqueCardNumber() {
        String cardNumber;
        String numberHash;

        do {
            cardNumber = generateCardNumber();
            numberHash = cardDataEncryptor.generateSearchHash(cardNumber);
        } while (searchIndexRepository.existsByNumberHash(numberHash));

        return cardNumber;
    }

    private String generateCardNumber() {
        StringBuilder sb = new StringBuilder(BIN);
        for (int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }
        String numberWithoutCheckDigit = sb.toString();
        String checkDigit = calculateLuhnCheckDigit(numberWithoutCheckDigit);
        sb.append(checkDigit);
        return sb.toString();
    }

    private String calculateLuhnCheckDigit(String number) {
        int sum = 0;
        boolean alternate = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(number.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) n = (n % 10) + 1;
            }
            sum += n;
            alternate = !alternate;
        }
        return String.valueOf((10 - (sum % 10)) % 10);
    }
}
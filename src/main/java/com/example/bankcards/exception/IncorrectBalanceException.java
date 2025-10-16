package com.example.bankcards.exception;

public class IncorrectBalanceException extends RuntimeException {
    public IncorrectBalanceException(String message) {
        super(message);
    }
}

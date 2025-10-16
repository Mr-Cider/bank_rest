package com.example.bankcards.exception;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Collections;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFoundException(final NotFoundException e) {
        return new ApiError(
                ErrorStatus.NOT_FOUND,
                "Resource not found",
                e.getMessage(),
                Collections.emptyList());
    }

    @ExceptionHandler(TransferException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleTransferException(final TransferException e) {
        return new ApiError(
                ErrorStatus.CONFLICT,
                "Transfer operation failed",
                e.getMessage(),
                Collections.emptyList());
    }

    @ExceptionHandler(IncorrectBalanceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleIncorrectBalanceException(final IncorrectBalanceException e) {
        return new ApiError(
                ErrorStatus.BAD_REQUEST,
                "Invalid balance operation",
                e.getMessage(),
                Collections.emptyList());
    }

    @ExceptionHandler(InvalidStatusException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidStatusException(final InvalidStatusException e) {
        return new ApiError(
                ErrorStatus.BAD_REQUEST,
                "Invalid status operation",
                e.getMessage(),
                Collections.emptyList());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidationException(final MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = String.format(
                "Field: %s. Error: %s. Value: %s",
                fieldError.getField(),
                fieldError.getDefaultMessage(),
                fieldError.getRejectedValue()
        );
        return new ApiError(
                ErrorStatus.BAD_REQUEST,
                "Validation failed",
                message,
                Collections.emptyList());
    }

    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleConstraintViolationException(final jakarta.validation.ConstraintViolationException e) {
        return new ApiError(
                ErrorStatus.BAD_REQUEST,
                "Request validation failed",
                e.getMessage(),
                Collections.emptyList());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleGenericException(final Exception e) {
        return new ApiError(
                ErrorStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred",
                Collections.emptyList());
    }
}
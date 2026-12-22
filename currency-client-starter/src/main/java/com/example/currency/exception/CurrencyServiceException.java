package com.example.currency.exception;

public class CurrencyServiceException extends RuntimeException{

    public CurrencyServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public CurrencyServiceException(String message) {
        super(message);
    }
}

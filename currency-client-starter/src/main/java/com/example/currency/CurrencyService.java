package com.example.currency;

import com.example.currency.dto.ExchangeRateResponse;

import java.rmi.UnexpectedException;

public interface CurrencyService {
    ExchangeRateResponse getExchangeRate(String fromCurrency, String toCurrency) throws UnexpectedException;
}

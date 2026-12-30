package com.example.currency;

import com.example.currency.dto.ExchangeRateResponse;

public interface CurrencyService {
    ExchangeRateResponse getExchangeRate(String fromCurrency, String toCurrency);
}

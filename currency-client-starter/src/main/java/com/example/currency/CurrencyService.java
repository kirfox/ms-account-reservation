package com.example.currency;

import java.math.BigDecimal;

public interface CurrencyService {
    BigDecimal getExchangeRate(String fromCurrency, String toCurrency);
}

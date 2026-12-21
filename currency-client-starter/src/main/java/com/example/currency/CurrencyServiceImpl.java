package com.example.currency;

import com.example.currency.dto.ExchangeRateResponse;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

public class CurrencyServiceImpl implements CurrencyService{

    private final RestTemplate restTemplate;
    private final CurrencyClientProperties currencyClientProperties;

    public CurrencyServiceImpl(RestTemplate restTemplate, CurrencyClientProperties currencyClientProperties) {
        this.restTemplate = restTemplate;
        this.currencyClientProperties = currencyClientProperties;
    }

    @Override
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {

        String url = currencyClientProperties.getBaseUrl();
        String requestUrl = url + "/latest?from=" + fromCurrency + "&to=" + toCurrency;
        ExchangeRateResponse response = restTemplate.getForObject(requestUrl, ExchangeRateResponse.class);
        return response.getRates().get(toCurrency);
    }
}

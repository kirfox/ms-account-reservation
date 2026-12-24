package com.example.currency;

import com.example.currency.dto.ExchangeRateResponse;
import com.example.currency.exception.CurrencyServiceException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.rmi.UnexpectedException;

public class CurrencyServiceImpl implements CurrencyService {

    private static final String EXCHANGE_RATE_URL = "%s/latest?from=%s&to=%s";

    private final RestTemplate restTemplate;
    private final CurrencyClientProperties currencyClientProperties;

    public CurrencyServiceImpl(RestTemplate restTemplate, CurrencyClientProperties currencyClientProperties) {
        this.restTemplate = restTemplate;
        this.currencyClientProperties = currencyClientProperties;
    }

    @Override
    public ExchangeRateResponse getExchangeRate(String fromCurrency, String toCurrency) throws UnexpectedException {
        String requestUrl = EXCHANGE_RATE_URL.formatted(
                currencyClientProperties.getBaseUrl(),
                fromCurrency,
                toCurrency
        );

        try {
            ExchangeRateResponse response = restTemplate.getForObject(
                    requestUrl,
                    ExchangeRateResponse.class);
            if (response == null
                    || response.getRates() == null
                    || !response.getRates().containsKey(toCurrency)) {
                throw new CurrencyServiceException("Exchange rate not found for currency: " + toCurrency);
            }

            return response;
        } catch (RestClientException e) {
            throw new CurrencyServiceException("Failed to get exchange rate from external API", e);
        } catch (Exception ex) {
            throw new UnexpectedException("Unexpected error", ex);
        }
    }
}

package com.example.currency;

import com.example.currency.dto.ExchangeRateResponse;
import com.example.currency.exception.CurrencyServiceException;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

public class CurrencyServiceImpl implements CurrencyService {

    private static final String EXCHANGE_RATE_URL = "%s/latest?from=%s&to=%s";

    private final RestTemplate restTemplate;
    private final CurrencyClientProperties currencyClientProperties;
    private final MeterRegistry meterRegistry;

    public CurrencyServiceImpl(RestTemplate restTemplate,
                               CurrencyClientProperties currencyClientProperties,
                               MeterRegistry meterRegistry) {
        this.restTemplate = restTemplate;
        this.currencyClientProperties = currencyClientProperties;
        this.meterRegistry = meterRegistry;
    }

    @Override
    @Cacheable(
            value = "exchangeRates",
            key = "#fromCurrency + '_' + #toCurrency"
    )
    public ExchangeRateResponse getExchangeRate(String fromCurrency, String toCurrency) {
        String requestUrl = EXCHANGE_RATE_URL.formatted(
                currencyClientProperties.getBaseUrl(),
                fromCurrency,
                toCurrency
        );

        try {
            meterRegistry.counter("currency.exchange.rate.requests").increment();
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
            throw new CurrencyServiceException("Unexpected error", ex);
        }
    }
}

package com.example.msaccountreservation.service;

import com.example.currency.CurrencyService;
import com.example.currency.dto.ExchangeRateResponse;
import com.example.msaccountreservation.dto.ClientSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.openapitools.model.ClientDetailsResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ClientReportServiceImpl implements ClientReportService {

    private final ClientService clientService;
    private final CurrencyService currencyService;

    @Qualifier("currencyTaskExecutor")
    private final ThreadPoolTaskExecutor currencyTaskExecutor;

    @Override
    public CompletableFuture<ClientSummaryResponse> getClientSummary(UUID clientId) {

        CompletableFuture<ClientDetailsResponse> clientFuture = CompletableFuture
                .supplyAsync(() -> clientService.getClient(clientId), currencyTaskExecutor);

        CompletableFuture<ExchangeRateResponse> currencyUSDToEURFuture = CompletableFuture
                .supplyAsync(() -> currencyService.getExchangeRate("USD", "EUR"), currencyTaskExecutor);

        CompletableFuture<ExchangeRateResponse> currencyEURToUSDFuture = CompletableFuture
                .supplyAsync(() -> currencyService.getExchangeRate("EUR", "USD"), currencyTaskExecutor);

        return CompletableFuture.allOf(clientFuture, currencyUSDToEURFuture, currencyEURToUSDFuture)
                .thenApply(ignored -> {
                    ClientDetailsResponse client = clientFuture.join();
                    ExchangeRateResponse usd = currencyUSDToEURFuture.join();
                    ExchangeRateResponse euro = currencyEURToUSDFuture.join();

                    BigDecimal usdRate = usd.getRates().get("EUR");
                    BigDecimal euroRate = euro.getRates().get("USD");

                    Map<String, BigDecimal> currencyMap =
                            Map.of("USD/EUR", usdRate, "EUR/USD", euroRate);

                    ClientSummaryResponse clientDto = new ClientSummaryResponse();
                    clientDto.setClient(client);
                    clientDto.setExchangeRates(currencyMap);

                    return clientDto;
                })
                .orTimeout(5, TimeUnit.SECONDS);
    }
}

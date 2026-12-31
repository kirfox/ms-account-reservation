package com.example.msaccountreservation.service;

import com.example.currency.CurrencyService;
import com.example.currency.dto.ExchangeRateResponse;
import com.example.msaccountreservation.dto.ClientSummaryResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.ClientDetailsResponse;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientReportServiceImplTest {

    @Mock
    private ClientService clientService;

    @Mock
    private CurrencyService currencyService;

    private ThreadPoolTaskExecutor executor;
    private ClientReportServiceImpl clientReportService;

    @BeforeEach
    void setUp() {
        executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(3);
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("test-async-");
        executor.initialize();

        clientReportService = new ClientReportServiceImpl(clientService, currencyService, executor);
    }

    @AfterEach
    void tearDown() {
        executor.shutdown();
    }

    @Test
    void getClientSummary_shouldReturnSummary_whenAllRequestsSuccessful() throws ExecutionException, InterruptedException, TimeoutException {
        UUID uuid = UUID.randomUUID();
        ClientDetailsResponse expectedClientResponse = new ClientDetailsResponse()
                .firstName("Ivan")
                .lastName("Ivanov");

        ExchangeRateResponse expectedUSDResponse = new ExchangeRateResponse();
        expectedUSDResponse.setAmount(BigDecimal.ONE);
        expectedUSDResponse.setBase("USD");
        expectedUSDResponse.setDate(LocalDate.of(2026, 12, 30));
        expectedUSDResponse.setRates(Map.of("EUR", new BigDecimal("0.85")));

        ExchangeRateResponse expectedEuroResponse = new ExchangeRateResponse();
        expectedEuroResponse.setAmount(BigDecimal.ONE);
        expectedEuroResponse.setBase("EUR");
        expectedEuroResponse.setDate(LocalDate.of(2026, 10, 30));
        expectedEuroResponse.setRates(Map.of("USD", new BigDecimal("1.50")));

        when(clientService.getClient(uuid)).thenReturn(expectedClientResponse);
        when(currencyService.getExchangeRate("USD", "EUR")).thenReturn(expectedUSDResponse);
        when(currencyService.getExchangeRate("EUR", "USD")).thenReturn(expectedEuroResponse);

        CompletableFuture<ClientSummaryResponse> resultFuture = clientReportService.getClientSummary(uuid);

        ClientSummaryResponse result = resultFuture.get(3, TimeUnit.SECONDS);

        assertEquals(expectedClientResponse, result.getClient());
        assertEquals(new BigDecimal("0.85"), result.getExchangeRates().get("USD/EUR"));
        assertEquals(new BigDecimal("1.50"), result.getExchangeRates().get("EUR/USD"));

        verify(clientService, times(1)).getClient(uuid);
        verify(currencyService, times(1)).getExchangeRate("USD", "EUR");
        verify(currencyService, times(1)).getExchangeRate("EUR", "USD");

    }

    @Test
    void checkingParallelStream() throws InterruptedException, ExecutionException, TimeoutException {
        UUID uuid = UUID.randomUUID();
        ClientDetailsResponse expectedClientResponse = new ClientDetailsResponse()
                .firstName("Ivan")
                .lastName("Ivanov");

        ExchangeRateResponse expectedUSDResponse = new ExchangeRateResponse();
        expectedUSDResponse.setAmount(BigDecimal.ONE);
        expectedUSDResponse.setBase("USD");
        expectedUSDResponse.setDate(LocalDate.of(2026, 12, 30));
        expectedUSDResponse.setRates(Map.of("EUR", new BigDecimal("0.85")));

        ExchangeRateResponse expectedEuroResponse = new ExchangeRateResponse();
        expectedEuroResponse.setAmount(BigDecimal.ONE);
        expectedEuroResponse.setBase("EUR");
        expectedEuroResponse.setDate(LocalDate.of(2026, 10, 30));
        expectedEuroResponse.setRates(Map.of("USD", new BigDecimal("1.50")));

        CountDownLatch started = new CountDownLatch(3);
        CountDownLatch release = new CountDownLatch(1);

        when(clientService.getClient(uuid)).thenAnswer(invocation -> {
            started.countDown();
            release.await();
            return expectedClientResponse;
        });
        when(currencyService.getExchangeRate("USD", "EUR")).thenAnswer(invocation -> {
            started.countDown();
            release.await();
            return expectedUSDResponse;
        });
        when(currencyService.getExchangeRate("EUR", "USD")).thenAnswer(invocation -> {
            started.countDown();
            release.await();
            return expectedEuroResponse;
        });

        CompletableFuture<ClientSummaryResponse> future =
                clientReportService.getClientSummary(uuid);

        try {
            assertTrue(started.await(2, TimeUnit.SECONDS));
        } finally {
            release.countDown();
        }

        ClientSummaryResponse result = future.get(3, TimeUnit.SECONDS);

        assertNotNull(result);

        verify(clientService, times(1)).getClient(uuid);
        verify(currencyService, times(1)).getExchangeRate("USD", "EUR");
        verify(currencyService, times(1)).getExchangeRate("EUR", "USD");
    }
}

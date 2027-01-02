package com.example.currency;

import com.example.currency.config.RedisCacheConfig;
import com.example.currency.dto.ExchangeRateResponse;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.redis.DataRedisTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Testcontainers
@DataRedisTest
@TestPropertySource(properties = {
        "app.currency-client.base-url=https://api.frankfurter.app",
        "app.currency-client.connect-timeout=3s",
        "app.currency-client.read-timeout=5s",
        "spring.data.redis.repositories.enabled=false"
})
@ContextConfiguration(classes = {
        CurrencyAutoConfiguration.class,
        RedisCacheConfig.class,
        CurrencyServiceCacheTest.TestConfig.class
})
public class CurrencyServiceCacheTest {

    @Container
    static final GenericContainer<?> redis =
            new GenericContainer<>("redis:7")
                    .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @TestConfiguration
    static class TestConfig {

        @Bean
        MeterRegistry meterRegistry() {
            return new SimpleMeterRegistry();
        }
    }

    @Autowired
    private CurrencyService currencyService;

    @Autowired
    private MeterRegistry meterRegistry;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @MockitoBean
    private RestTemplate restTemplate;

    @Test
    void getExchangeRate_shouldCacheResult() {
        ExchangeRateResponse expectedResponse = new ExchangeRateResponse();
        expectedResponse.setAmount(BigDecimal.ONE);
        expectedResponse.setBase("USD");
        expectedResponse.setDate(LocalDate.of(2026, 12, 30));
        expectedResponse.setRates(Map.of("EUR", new BigDecimal("0.85")));

        when(restTemplate.getForObject(
                anyString(),
                eq(ExchangeRateResponse.class)
        )).thenReturn(expectedResponse);

        ExchangeRateResponse firstCall = currencyService.getExchangeRate("USD", "EUR");
        ExchangeRateResponse secondCall = currencyService.getExchangeRate("USD", "EUR");

        Boolean keyExists = stringRedisTemplate.hasKey("exchangeRates::USD_EUR");

        assertTrue(keyExists);

        assertEquals(
                1.0,
                meterRegistry.counter("currency.exchange.rate.requests").count()
        );

        assertEquals(expectedResponse, firstCall);
        assertEquals(expectedResponse, secondCall);

        verify(restTemplate, times(1)).getForObject(
                anyString(),
                eq(ExchangeRateResponse.class)
        );
    }
}

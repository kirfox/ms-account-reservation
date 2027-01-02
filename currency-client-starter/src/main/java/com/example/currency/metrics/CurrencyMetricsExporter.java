package com.example.currency.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CurrencyMetricsExporter {

    private final MeterRegistry meterRegistry;

    public void incrementExchangeRateRequests() {
        meterRegistry.counter("currency.exchange.rate.requests").increment();
    }
}

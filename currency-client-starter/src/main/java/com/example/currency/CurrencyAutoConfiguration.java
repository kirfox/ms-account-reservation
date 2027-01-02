package com.example.currency;

import com.example.currency.config.RedisCacheConfig;
import com.example.currency.metrics.CurrencyMetricsExporter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestTemplate;

@AutoConfiguration
@EnableConfigurationProperties(CurrencyClientProperties.class)
@Import({
        CurrencyClientConfiguration.class,
        RedisCacheConfig.class
})
public class CurrencyAutoConfiguration {

    @Bean
    CurrencyService currencyService(RestTemplate restTemplate,
                                    CurrencyClientProperties properties,
                                    CurrencyMetricsExporter currencyMetricsExporter) {
        return new CurrencyServiceImpl(restTemplate, properties, currencyMetricsExporter);
    }

    @Bean
    CurrencyMetricsExporter currencyMetricsExporter(MeterRegistry meterRegistry) {
        return new CurrencyMetricsExporter(meterRegistry);
    }
}

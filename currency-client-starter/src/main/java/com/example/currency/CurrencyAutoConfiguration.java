package com.example.currency;

import com.example.currency.config.RedisCacheConfig;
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
    CurrencyService currencyService(RestTemplate restTemplate, CurrencyClientProperties properties, MeterRegistry meterRegistry) {
        return new CurrencyServiceImpl(restTemplate, properties, meterRegistry);
    }
}

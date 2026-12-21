package com.example.currency;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestTemplate;

@AutoConfiguration
@EnableConfigurationProperties(CurrencyClientProperties.class)
@Import(CurrencyClientConfiguration.class)
public class CurrencyAutoConfiguration {

    @Bean
    CurrencyService CurrencyService(RestTemplate restTemplate, CurrencyClientProperties properties) {
        return new CurrencyServiceImpl(restTemplate, properties);
    }

}

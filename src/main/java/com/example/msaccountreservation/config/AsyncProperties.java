package com.example.msaccountreservation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.async")
@Getter
@Setter
public class AsyncProperties {

    private int corePoolSize;
    private int maxPoolSize;
    private int queueCapacity;

}

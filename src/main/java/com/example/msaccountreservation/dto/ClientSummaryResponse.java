package com.example.msaccountreservation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.openapitools.model.ClientDetailsResponse;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class ClientSummaryResponse {

    @JsonProperty("client")
    private ClientDetailsResponse client;

    @JsonProperty("exchangeRates")
    private Map<String, BigDecimal> exchangeRates;
}

package com.example.msaccountreservation.dto;

import com.example.msaccountreservation.enums.ClientEventType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ClientChangedEvent {

    @JsonProperty("eventId")
    private UUID eventId;

    @JsonProperty("clientId")
    private UUID clientId;

    @JsonProperty("eventType")
    private ClientEventType eventType;

    @JsonProperty("timestamp")
    private Instant timestamp;
}

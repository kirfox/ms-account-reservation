package com.example.msaccountreservation.service;

import com.example.msaccountreservation.dto.ClientChangedEvent;

public interface ClientEventProcessingService {

    void process(ClientChangedEvent event);
}

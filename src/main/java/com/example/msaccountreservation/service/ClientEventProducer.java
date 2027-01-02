package com.example.msaccountreservation.service;

import com.example.msaccountreservation.dto.ClientChangedEvent;

public interface ClientEventProducer {

    void send(ClientChangedEvent event);
}

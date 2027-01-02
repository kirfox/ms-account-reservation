package com.example.msaccountreservation.service;

import com.example.msaccountreservation.dto.ClientChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientEventProducerImpl implements ClientEventProducer{

    private final KafkaTemplate<String, ClientChangedEvent> kafkaTemplate;

    @Value("${app.kafka.client-events-topic}")
    private String topic;

    @Override
    public void send(ClientChangedEvent event) {
        kafkaTemplate.send(topic, String.valueOf(event.getClientId()), event);
    }
}

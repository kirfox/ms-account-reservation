package com.example.msaccountreservation.consumer;

import com.example.msaccountreservation.dto.ClientChangedEvent;
import com.example.msaccountreservation.service.ClientEventProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientEventConsumer {

    private final ClientEventProcessingService clientEventProcessingService;

    @KafkaListener(
            topics = "${app.kafka.client-events-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    void consume(ClientChangedEvent event, Acknowledgment acknowledgment) {
        clientEventProcessingService.process(event);
        acknowledgment.acknowledge();
    }
}

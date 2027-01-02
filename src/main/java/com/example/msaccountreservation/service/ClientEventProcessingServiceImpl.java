package com.example.msaccountreservation.service;

import com.example.msaccountreservation.dto.ClientChangedEvent;
import com.example.msaccountreservation.entity.ClientEventLogEntity;
import com.example.msaccountreservation.repository.ClientEventLogRepository;
import com.example.msaccountreservation.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ClientEventProcessingServiceImpl implements ClientEventProcessingService{

    private final ProcessedEventRepository processedEventRepository;
    private final ClientEventLogRepository clientEventLogRepository;

    @Transactional
    @Override
    public void process(ClientChangedEvent event) {
        if (processedEventRepository.tryRegisterEvent(
                event.getClientId(),
                event.getEventId(),
                event.getTimestamp()) == 1) {
            ClientEventLogEntity clientEventLog = new ClientEventLogEntity();

            clientEventLog.setClientId(event.getClientId());
            clientEventLog.setEventId(event.getEventId());
            clientEventLog.setEventType(event.getEventType());
            clientEventLog.setProcessedAt(Instant.now());

            clientEventLogRepository.save(clientEventLog);
        }
    }
}

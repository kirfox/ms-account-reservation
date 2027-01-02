package com.example.msaccountreservation;

import com.example.msaccountreservation.dto.ClientChangedEvent;
import com.example.msaccountreservation.enums.ClientEventType;
import com.example.msaccountreservation.repository.ClientEventLogRepository;
import com.example.msaccountreservation.repository.ProcessedEventRepository;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
public class ClientEventConsumerIntegrationTest {

    @Container
    static KafkaContainer kafka =
            new KafkaContainer(
                    DockerImageName.parse("apache/kafka:4.1.1")
            );

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.kafka.bootstrap-servers",
                kafka::getBootstrapServers
        );
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ProcessedEventRepository processedEventRepository;

    @Autowired
    private ClientEventLogRepository clientEventLogRepository;

    @Autowired
    private KafkaTemplate<String, ClientChangedEvent> kafkaTemplate;

    @BeforeAll
    static void createTopic() throws Exception {
        try (AdminClient adminClient = AdminClient.create(
                Map.of(
                        AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                        kafka.getBootstrapServers()
                ))) {

            NewTopic topic = new NewTopic("client-events", 3, (short) 1);

            adminClient.createTopics(List.of(topic)).all().get();
        }
    }

    private long getConsumerOffset(TopicPartition partition) throws Exception {
        try (AdminClient adminClient = AdminClient.create(
                Map.of(
                        AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                        kafka.getBootstrapServers()
                ))) {

            return adminClient
                    .listConsumerGroupOffsets("client-events-group")
                    .partitionsToOffsetAndMetadata()
                    .get(5, TimeUnit.SECONDS)
                    .getOrDefault(partition, null)
                    .offset();
        }
    }

    @Test
    void shouldProcessNewEvent() throws Exception {
        UUID clientId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

        ClientChangedEvent event = new ClientChangedEvent();
        event.setEventId(eventId);
        event.setClientId(clientId);
        event.setEventType(ClientEventType.CREATED);
        event.setTimestamp(Instant.now());

        kafkaTemplate.send("client-events", clientId.toString(), event)
                .get(5, TimeUnit.SECONDS);

        await()
                .atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertTrue(processedEventRepository.existsByClientIdAndEventId(clientId, eventId));
                    assertTrue(clientEventLogRepository.existsByClientIdAndEventId(clientId, eventId));
                });
    }

    @Test
    void shouldIgnoreDuplicateEvent() throws Exception {
        UUID clientId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

        ClientChangedEvent event = new ClientChangedEvent();
        event.setEventId(eventId);
        event.setClientId(clientId);
        event.setEventType(ClientEventType.CREATED);
        event.setTimestamp(Instant.now());

        var sendResult = kafkaTemplate.send(
                "client-events",
                clientId.toString(),
                event
        ).get(5, TimeUnit.SECONDS);

        await()
                .atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertTrue(processedEventRepository.existsByClientIdAndEventId(clientId, eventId));
                });

        TopicPartition partition = new TopicPartition(
                sendResult.getRecordMetadata().topic(),
                sendResult.getRecordMetadata().partition()
        );

        var sendResult2 = kafkaTemplate.send(
                "client-events",
                clientId.toString(),
                event
        ).get(5, TimeUnit.SECONDS);

        long expectedOffset = sendResult2.getRecordMetadata().offset() + 1;

        await()
                .atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertTrue(getConsumerOffset(partition) >= expectedOffset);
                });

        assertEquals(1, processedEventRepository.countByClientIdAndEventId(clientId, eventId));
        assertEquals(1, clientEventLogRepository.countByClientIdAndEventId(clientId, eventId));
    }
}

package com.example.msaccountreservation.entity;

import com.example.msaccountreservation.enums.ClientEventType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "client_event_log",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_client_event_log_event",
                        columnNames = {"client_id", "event_id"}
                )
        })
public class ClientEventLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.PRIVATE)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "event_type", nullable = false)
    private ClientEventType eventType;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;
}

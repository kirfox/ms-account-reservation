package com.example.msaccountreservation.repository;

import com.example.msaccountreservation.entity.ProcessedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEventEntity, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO processed_events (client_id, event_id, processed_at)
            VALUES (:clientId, :eventId, :processedAt)
            ON CONFLICT (client_id, event_id) DO NOTHING
            """,nativeQuery = true)
    int tryRegisterEvent(
            @Param("clientId") UUID clientId,
            @Param("eventId") UUID eventId,
            @Param("processedAt") Instant processedAt
    );

    boolean existsByClientIdAndEventId(UUID clientId, UUID eventId);
    long countByClientIdAndEventId(UUID clientId, UUID eventId);
}

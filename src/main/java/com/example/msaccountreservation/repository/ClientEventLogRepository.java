package com.example.msaccountreservation.repository;

import com.example.msaccountreservation.entity.ClientEventLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ClientEventLogRepository extends JpaRepository<ClientEventLogEntity, UUID> {

    boolean existsByClientIdAndEventId(UUID clientId, UUID eventId);
    long countByClientIdAndEventId(UUID clientId, UUID eventId);
}

package com.example.msaccountreservation.repository;

import com.example.msaccountreservation.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, UUID> {

    boolean existsByClientIdAndStatus_NameIn(UUID clientId, Collection<String> names);
}

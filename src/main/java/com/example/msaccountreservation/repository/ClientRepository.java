package com.example.msaccountreservation.repository;

import com.example.msaccountreservation.entity.ClientEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {

    boolean existsByMdmCode(Long mdmCode);
    Optional<ClientEntity> getClientEntityById(UUID id);

    @Query("""
        SELECT c FROM ClientEntity c
        WHERE (:lastName IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT(CAST(:lastName AS string), '%')))
        AND (:mdmId IS NULL OR c.mdmCode = :mdmId)
        """)
    Page<ClientEntity> findAllByFilters(
            @Param("lastName") String lastName,
            @Param("mdmId") Long mdmId,
            Pageable pageable
    );
}

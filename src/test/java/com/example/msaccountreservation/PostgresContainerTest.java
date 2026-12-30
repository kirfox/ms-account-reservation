package com.example.msaccountreservation;

import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientStatus;
import com.example.msaccountreservation.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class PostgresContainerTest {

    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void beforeEach() {
        clientRepository.deleteAll();
    }

    private ClientEntity createClient(String fullName, Long mdmCode) {
        ClientEntity client = new ClientEntity();
        client.setFullName(fullName);
        client.setMdmCode(mdmCode);
        client.setStatus(ClientStatus.ACTIVE);

        return clientRepository.save(client);
    }

    @Test
    void repository_shouldSaveAndReadClientEntity() {

        ClientEntity savedEntity = createClient("Test testovich", 123L);

        ClientEntity foundEntity = clientRepository
                .findById(savedEntity.getId())
                .orElseThrow();

        assertNotNull(savedEntity.getId());
        assertNotNull(foundEntity.getCreatedAt());
        assertNotNull(foundEntity.getUpdatedAt());

        assertEquals(savedEntity.getFullName(), foundEntity.getFullName());
        assertEquals(savedEntity.getMdmCode(), foundEntity.getMdmCode());
        assertEquals(savedEntity.getStatus(), foundEntity.getStatus());
        assertEquals(savedEntity.getId(), foundEntity.getId());
    }

    @Test
    void repository_shouldCheckClientExistsByMdmCode() {

        createClient("Test testovich", 123L);

        assertTrue(clientRepository.existsByMdmCode(123L));
        assertFalse(clientRepository.existsByMdmCode(99L));
    }

    @Test
    void repository_shouldFindClientsByFields() {

        createClient("Test testovich", 123L);
        createClient("Ivanov Ivan", 124L);

        Page<ClientEntity> filterByLastName = clientRepository.findAllByFilters("Test", null, PageRequest.of(0, 20));
        Page<ClientEntity> filterByMdmCode = clientRepository.findAllByFilters(null, 124L, PageRequest.of(0, 20));
        Page<ClientEntity> filterByPage = clientRepository.findAllByFilters(null, null, PageRequest.of(0, 1));

        assertEquals(1, filterByLastName.getTotalElements());
        assertEquals(1, filterByMdmCode.getTotalElements());
        assertEquals(2, filterByPage.getTotalPages());
    }

    @Test
    void repository_shouldUpdateClient() {

        ClientEntity savedEntity =  createClient("Test testovich", 123L);

        savedEntity.setFullName("Ivanov Ivan");
        clientRepository.save(savedEntity);

        ClientEntity updatedEntity = clientRepository.findById(savedEntity.getId()).orElseThrow();

        assertEquals("Ivanov Ivan", updatedEntity.getFullName());
    }
}


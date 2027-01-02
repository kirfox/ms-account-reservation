package com.example.msaccountreservation;

import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientStatus;
import com.example.msaccountreservation.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ClientIntegrationTest {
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

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void beforeEach() {
        clientRepository.deleteAll();
    }

    private static final String REQUEST_BODY = """
        {
            "mdmId": 12345,
            "firstName": "Ivan",
            "lastName": "Ivanov",
            "middleName": "Ivanovich",
            "citizenship": "RU"
        }
        """;

    private ClientEntity createClient() throws Exception {
        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated());

        return clientRepository.findAll().get(0);
    }

    @Test
    void shouldCreateClient() throws Exception {

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mdmId").value(12345))
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.lastName").value("Ivanov"));

        ClientEntity savedClient = clientRepository
                .findAll()
                .get(0);

        assertEquals(12345L, savedClient.getMdmCode());
        assertEquals("Ivanov Ivan Ivanovich", savedClient.getFullName());
        assertEquals(ClientStatus.ACTIVE, savedClient.getStatus());
    }

    @Test
    void shouldReturnConflictWhenCreatingDuplicateClient() throws Exception {

        String requestBody = """
            {
                "mdmId": 12345,
                "firstName": "Ivan",
                "lastName": "Ivanov"
            }
            """;

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());

        assertEquals(1, clientRepository.count());
    }

    @Test
    void shouldGetClient() throws Exception {

        ClientEntity savedClient = createClient();

        mockMvc.perform(get("/clients/"+savedClient.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mdmId").value(12345))
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.lastName").value("Ivanov"))
                .andExpect(jsonPath("$.middleName").value("Ivanovich"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/clients/"+ UUID.randomUUID()))
                .andExpect(status().isNotFound());

    }

    @Test
    void shouldGetClients() throws Exception {

        String requestBody1 = """
            {
                "mdmId": 12,
                "firstName": "Test",
                "lastName": "Testov",
                "middleName": "Ivanovich",
                "citizenship": "RU"
            }
            """;

        String requestBody2 = """
            {
                "mdmId": 123,
                "firstName": "Test",
                "lastName": "Testov",
                "middleName": "Ivanovich",
                "citizenship": "RU"
            }
            """;
        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody1))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody2))
                .andExpect(status().isCreated());


        mockMvc.perform(get("/clients")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.pageable.totalElements").value(3))
                .andExpect(jsonPath("$.pageable.totalPages").value(2));

        mockMvc.perform(get("/clients")
                        .param("mdmId", "12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].mdmId").value(12345))
                .andExpect(jsonPath("$.pageable.totalPages").value(1));

        mockMvc.perform(get("/clients")
                        .param("lastName", "Ivanov"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].lastName").value("Ivanov"))
                .andExpect(jsonPath("$.pageable.totalElements").value(1));
    }

    @Test
    void shouldUpdateClient() throws Exception {

        String updateRequestBody = """
            {
                "firstName": "Petr",
                "lastName": "Petrov",
                "middleName": "Petrovich",
                "citizenship": "BY"
            }
            """;

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated());

        ClientEntity savedClient = clientRepository
                .findAll()
                .get(0);

        mockMvc.perform(put("/clients/" + savedClient.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Petr"))
                .andExpect(jsonPath("$.lastName").value("Petrov"))
                .andExpect(jsonPath("$.mdmId").value(12345));

        Optional<ClientEntity> clientOptional = clientRepository
                .getClientEntityById(savedClient.getId());

        ClientEntity updatedClient = clientOptional.get();

        assertEquals("Petrov Petr Petrovich", updatedClient.getFullName());
        assertEquals("BY", updatedClient.getCitizenship());

        mockMvc.perform(put("/clients/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSoftDeleteClient() throws Exception {

        ClientEntity savedClient = createClient();

        mockMvc.perform(delete("/clients/" + savedClient.getId()))
                .andExpect(status().isNoContent());

        Optional<ClientEntity> optionalClient =
                clientRepository.getClientEntityById(savedClient.getId());

        ClientEntity deletedClient = optionalClient.get();

        assertEquals(ClientStatus.DELETED, deletedClient.getStatus());
        assertEquals(1, clientRepository.count());

        mockMvc.perform(delete("/clients/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());

    }

    @Test
    void shouldCheckClientExists() throws Exception {

        ClientEntity savedClient = createClient();

        mockMvc.perform(get("/clients/" + savedClient.getId() +"/exists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true))
                .andExpect(jsonPath("$.clientId").value(savedClient.getId().toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        assertEquals(1, clientRepository.count());

        mockMvc.perform(get("/clients/" + UUID.randomUUID() +"/exists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(false));
    }
}

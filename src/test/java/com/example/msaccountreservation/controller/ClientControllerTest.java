package com.example.msaccountreservation.controller;

import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientStatus;
import com.example.msaccountreservation.exception.ClientAlreadyExistsException;
import com.example.msaccountreservation.exception.ClientNotFoundException;
import com.example.msaccountreservation.mapper.ClientMapper;
import com.example.msaccountreservation.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientControllerTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientController clientController;

    @Test
    void createClient_shouldThrowException_whenClientAlreadyExists() {

        CreateClientRequest request = new CreateClientRequest()
                .mdmId(123L);

        when(clientRepository.existsByMdmCode(123L))
                .thenReturn(true);

        assertThrows(
                ClientAlreadyExistsException.class,
                () -> clientController.createClient(request)
        );

        verify(clientRepository, never())
                .save(any(ClientEntity.class));
    }

    @Test
    void createClient() {

        CreateClientRequest request = new CreateClientRequest()
                .mdmId(123L)
                .firstName("Ivan")
                .lastName("Ivanov");

        when(clientRepository.existsByMdmCode(123L))
                .thenReturn(false);

        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<ClientResponse> responseEntity = clientController.createClient(request);
        ClientResponse body = responseEntity.getBody();

        assertEquals(201, responseEntity.getStatusCode().value());
        assertNotNull(body);
        assertEquals(123L, body.getMdmId());
        assertEquals("Ivan", body.getFirstName());
        assertEquals("Ivanov", body.getLastName());
        assertEquals(ClientResponse.StatusEnum.ACTIVE, body.getStatus());

        verify(clientRepository, times(1)).save(any(ClientEntity.class));

        ArgumentCaptor<ClientEntity> captor =
                ArgumentCaptor.forClass(ClientEntity.class);

        verify(clientRepository).save(captor.capture());

        ClientEntity savedClient = captor.getValue();

        assertEquals("Ivanov Ivan", savedClient.getFullName());
        assertEquals(123L, savedClient.getMdmCode());
        assertEquals(ClientStatus.ACTIVE, savedClient.getStatus());
    }

    @Test
    void getClient_shouldReturnClient_whenClientExists() {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();

        when(clientRepository.getClientEntityById(uuid)).thenReturn(clientEntity);
        when(clientMapper.toClientDetailsResponse(clientEntity))
                .thenReturn(new ClientDetailsResponse());

        ResponseEntity<ClientDetailsResponse> response = clientController.getClient(uuid);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        verify(clientMapper, times(1)).toClientDetailsResponse(clientEntity);
    }

    @Test
    void getClient_shouldThrowException_whenClientNotFound() {
        UUID uuid = UUID.randomUUID();

        when(clientRepository.getClientEntityById(uuid))
                .thenReturn(null);

        assertThrows(ClientNotFoundException.class,
                () -> clientController.getClient(uuid));

        verify(clientMapper, never()).toClientDetailsResponse(any(ClientEntity.class));
    }

    @Test
    void deleteClient_shouldReturnNoContent_whenClientExists() {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();

        when(clientRepository.getClientEntityById(uuid)).thenReturn(clientEntity);

        ResponseEntity<Void> response = clientController.deleteClient(uuid);

        assertEquals(204, response.getStatusCode().value());
        assertEquals(ClientStatus.DELETED, clientEntity.getStatus());

        verify(clientRepository, times(1)).save(clientEntity);
    }

    @Test
    void deleteClient_shouldThrowException_whenClientNotFound() {
        UUID uuid = UUID.randomUUID();

        when(clientRepository.getClientEntityById(uuid)).thenReturn(null);

        assertThrows(ClientNotFoundException.class,
                () -> clientController.deleteClient(uuid));

        verify(clientRepository, never()).save(any(ClientEntity.class));
    }

    @Test
    void existsClient_shouldReturnTrue_whenClientExists() throws Exception {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setStatus(ClientStatus.ACTIVE);

        Field idField = ClientEntity.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(clientEntity, uuid);

        when(clientRepository.getClientEntityById(uuid)).thenReturn(clientEntity);

        ResponseEntity<ExistsClient200Response> response = clientController.existsClient(uuid);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().getExists());
        assertEquals(uuid, response.getBody().getClientId());
        assertEquals(clientEntity.getStatus().name(), response.getBody().getStatus().name());
    }

    @Test
    void existsClient_shouldReturnFalse_whenClientNotFound() {
        UUID uuid = UUID.randomUUID();

        when(clientRepository.getClientEntityById(uuid)).thenReturn(null);

        ResponseEntity<ExistsClient200Response> response = clientController.existsClient(uuid);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(false, response.getBody().getExists());
        assertEquals(uuid, response.getBody().getClientId());
        assertNull(response.getBody().getStatus());
    }

    @Test
    void getClients_shouldReturnClients_whenClientsExist() {

        ClientEntity clientEntity = new ClientEntity();

        Page<ClientEntity> pageResult = new PageImpl<>(
                List.of(clientEntity),
                PageRequest.of(0, 10),
                1
        );

        when(clientRepository.findAllByFilters(isNull(), isNull(), any(Pageable.class))).thenReturn(pageResult);

        when(clientMapper.toClientResponse(clientEntity))
                .thenReturn(new ClientResponse());

        ResponseEntity<ClientPageResponse> response = clientController.getClients(pageResult.getNumber(), pageResult.getSize(), null, null);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getContent().size());
        assertEquals(pageResult.getTotalPages(), response.getBody().getPageable().getTotalPages());
        assertEquals(pageResult.getTotalElements(), response.getBody().getPageable().getTotalElements());
        assertEquals(pageResult.getNumber(), response.getBody().getPageable().getPageNumber());
        assertEquals(pageResult.getSize(), response.getBody().getPageable().getPageSize());

        verify(clientMapper, times(1)).toClientResponse(clientEntity);
    }

    @Test
    void getClients_shouldReturnEmptyList_whenNoClientsExist() {

        Page<ClientEntity> pageResult = new PageImpl<>(
                List.of(),
                PageRequest.of(0, 10),
                0
        );

        when(clientRepository.findAllByFilters(isNull(), isNull(), any(Pageable.class))).thenReturn(pageResult);

        ResponseEntity<ClientPageResponse> response = clientController.getClients(pageResult.getNumber(), pageResult.getSize(), null, null);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().getContent().size());
        assertEquals(pageResult.getTotalPages(), response.getBody().getPageable().getTotalPages());
        assertEquals(pageResult.getTotalElements(), response.getBody().getPageable().getTotalElements());
        assertEquals(pageResult.getNumber(), response.getBody().getPageable().getPageNumber());
        assertEquals(pageResult.getSize(), response.getBody().getPageable().getPageSize());

        verify(clientMapper, never()).toClientResponse(any(ClientEntity.class));
    }

    @Test
    void getClients_shouldThrowException_whenPageIsNegative() {

        assertThrows(IllegalArgumentException.class,
                () -> clientController.getClients(-1, 10, null, null));

        verify(clientRepository, never()).findAllByFilters(isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getClients_shouldThrowException_whenSizeIsNegative() {

        assertThrows(IllegalArgumentException.class,
                () -> clientController.getClients(1, -1, null, null));

        verify(clientRepository, never()).findAllByFilters(isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void putClient_shouldUpdateClient_whenClientExists() throws Exception {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setFullName("Иванов Иван Иванович");
        clientEntity.setDocumentNumber("111111");

        Field idField = ClientEntity.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(clientEntity, uuid);

        when(clientRepository.getClientEntityById(uuid)).thenReturn(clientEntity);

        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(clientMapper.toClientResponse(clientEntity))
                .thenReturn(new ClientResponse());

        PutClientRequest putClientRequest = new PutClientRequest()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов")
                .documentNumber("2222222");

        ResponseEntity<ClientResponse> response = clientController.putClient(uuid, putClientRequest);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Кириллов Кирилл", clientEntity.getFullName());
        assertEquals("2222222", clientEntity.getDocumentNumber());

        verify(clientRepository, times(1)).save(clientEntity);
        verify(clientMapper,times(1)).toClientResponse(clientEntity);
    }

    @Test
    void putClient_shouldThrowException_whenClientNotFound() {

        UUID uuid = UUID.randomUUID();
        PutClientRequest putClientRequest = new PutClientRequest()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов")
                .documentNumber("2222222");

        when(clientRepository.getClientEntityById(uuid)).thenReturn(null);

        assertThrows(ClientNotFoundException.class,
                () -> clientController.putClient(uuid, putClientRequest));

        verify(clientRepository, never()).save(any(ClientEntity.class));
        verify(clientMapper, never()).toClientResponse(any(ClientEntity.class));
    }

    @Test
    void putClient_shouldKeepOldStatus_whenStatusIsNotProvided() throws Exception {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setFullName("Иванов Иван Иванович");
        clientEntity.setDocumentNumber("111111");
        clientEntity.setStatus(ClientStatus.ACTIVE);

        Field idField = ClientEntity.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(clientEntity, uuid);

        when(clientRepository.getClientEntityById(uuid)).thenReturn(clientEntity);

        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(clientMapper.toClientResponse(clientEntity))
                .thenReturn(new ClientResponse());

        PutClientRequest putClientRequest = new PutClientRequest()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов")
                .documentNumber("2222222");

        ResponseEntity<ClientResponse> response = clientController.putClient(uuid, putClientRequest);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(ClientStatus.ACTIVE, clientEntity.getStatus());

        verify(clientRepository, times(1)).save(clientEntity);
        verify(clientMapper,times(1)).toClientResponse(clientEntity);
    }
}

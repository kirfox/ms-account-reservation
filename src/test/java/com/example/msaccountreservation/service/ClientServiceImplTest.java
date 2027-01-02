package com.example.msaccountreservation.service;

import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientStatus;
import com.example.msaccountreservation.exception.ClientAlreadyExistsException;
import com.example.msaccountreservation.exception.ClientNotFoundException;
import com.example.msaccountreservation.mapper.ClientMapper;
import com.example.msaccountreservation.mapper.MapStructMapper;
import com.example.msaccountreservation.repository.AccountRepository;
import com.example.msaccountreservation.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @Mock
    private MapStructMapper mapStructMapper;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    @Test
    void createClient_shouldThrowException_whenClientAlreadyExists() {
        CreateClientRequest request = new CreateClientRequest()
                .mdmId(123L);

        when(clientRepository.existsByMdmCode(123L))
                .thenReturn(true);

        assertThrows(
                ClientAlreadyExistsException.class,
                () -> clientService.createClient(request)
        );

        verify(clientRepository, never())
                .save(any(ClientEntity.class));
        verify(clientMapper, never())
                .toEntity(any(CreateClientRequest.class));
    }

    @Test
    void createClient_shouldReturnClient_whenRequestIsValid() {
        ClientEntity clientEntity = new ClientEntity();
        CreateClientRequest request = new CreateClientRequest()
                .mdmId(123L)
                .firstName("Ivan")
                .lastName("Ivanov");
        ClientResponse expectedResponse = new ClientResponse()
                .mdmId(123L)
                .firstName("Ivan")
                .lastName("Ivanov");

        when(clientRepository.existsByMdmCode(123L)).thenReturn(false);
        when(clientMapper.toEntity(request)).thenReturn(clientEntity);
        when(clientRepository.save(any(ClientEntity.class))).thenReturn(clientEntity);
        when(clientMapper.toClientResponse(clientEntity)).thenReturn(expectedResponse);

        ClientResponse response = clientService.createClient(request);

        assertEquals(expectedResponse, response);

        verify(clientRepository).existsByMdmCode(123L);
        verify(clientRepository).save(clientEntity);
        verify(clientMapper).toClientResponse(clientEntity);
        verify(clientMapper).toEntity(request);
    }

    @Test
    void getClient_shouldReturnClient_whenClientExists() {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();
        ClientDetailsResponse expectedResponse = new ClientDetailsResponse()
                .firstName("Ivan")
                .lastName("Ivanov");

        when(clientRepository.getClientEntityById(uuid)).thenReturn(Optional.of(clientEntity));
        when(clientMapper.toClientDetailsResponse(clientEntity))
                .thenReturn(expectedResponse);

        ClientDetailsResponse response = clientService.getClient(uuid);

        assertEquals(expectedResponse, response);
        verify(clientMapper).toClientDetailsResponse(clientEntity);
        verify(clientRepository).getClientEntityById(uuid);
    }

    @Test
    void getClient_shouldThrowException_whenClientNotFound() {
        UUID uuid = UUID.randomUUID();

        when(clientRepository.getClientEntityById(uuid))
                .thenReturn(null);

        assertThrows(ClientNotFoundException.class,
                () -> clientService.getClient(uuid));

        verify(clientRepository).getClientEntityById(uuid);
        verify(clientMapper, never()).toClientDetailsResponse(any(ClientEntity.class));
    }

    @Test
    void deleteClient_shouldSetStatusDeleted_whenClientExists() {
        UUID uuid = UUID.randomUUID();
        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setStatus(ClientStatus.ACTIVE);

        when(clientRepository.getClientEntityById(uuid)).thenReturn(Optional.of(clientEntity));
        when(accountRepository.existsByClientIdAndStatus_NameIn(uuid, List.of("NEW", "IN_CREATION", "CREATED")))
                .thenReturn(false);

        clientService.deleteClient(uuid);

        assertEquals(ClientStatus.DELETED, clientEntity.getStatus());

        verify(clientRepository).save(clientEntity);
    }

    @Test
    void deleteClient_shouldThrowException_whenClientNotFound() {
        UUID uuid = UUID.randomUUID();

        when(clientRepository.getClientEntityById(uuid)).thenReturn(null);

        assertThrows(ClientNotFoundException.class,
                () -> clientService.deleteClient(uuid));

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

        when(clientRepository.getClientEntityById(uuid)).thenReturn(Optional.of(clientEntity));

        ExistsClient200Response response = clientService.existsClient(uuid);

        assertNotNull(response);
        assertTrue(response.getExists());
        assertEquals(uuid, response.getClientId());
        assertEquals(
                ExistsClient200Response.StatusEnum.ACTIVE,
                response.getStatus()
        );
    }

    @Test
    void existsClient_shouldReturnFalse_whenClientNotFound() {
        UUID uuid = UUID.randomUUID();

        when(clientRepository.getClientEntityById(uuid)).thenReturn(null);

        ExistsClient200Response response = clientService.existsClient(uuid);

        assertNotNull(response);
        assertFalse(response.getExists());
        assertEquals(uuid, response.getClientId());
        assertNull(response.getStatus());

        verify(clientRepository).getClientEntityById(uuid);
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

        ClientPageResponse response = clientService.getClients(0, 10, null, null);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals(pageResult.getTotalPages(), response.getPageable().getTotalPages());
        assertEquals(pageResult.getTotalElements(), response.getPageable().getTotalElements());
        assertEquals(pageResult.getNumber(), response.getPageable().getPageNumber());
        assertEquals(pageResult.getSize(), response.getPageable().getPageSize());

        verify(clientMapper).toClientResponse(clientEntity);
        verify(clientRepository).findAllByFilters(
                isNull(),
                isNull(),
                any(Pageable.class)
        );
    }

    @Test
    void getClients_shouldReturnEmptyList_whenNoClientsExist() {

        Page<ClientEntity> pageResult = new PageImpl<>(
                List.of(),
                PageRequest.of(0, 10),
                0
        );

        when(clientRepository.findAllByFilters(isNull(), isNull(), any(Pageable.class))).thenReturn(pageResult);

        ClientPageResponse response = clientService.getClients(pageResult.getNumber(), pageResult.getSize(), null, null);

        assertNotNull(response);
        assertEquals(0, response.getContent().size());
        assertEquals(pageResult.getTotalPages(), response.getPageable().getTotalPages());
        assertEquals(pageResult.getTotalElements(), response.getPageable().getTotalElements());
        assertEquals(pageResult.getNumber(), response.getPageable().getPageNumber());
        assertEquals(pageResult.getSize(), response.getPageable().getPageSize());

        verify(clientMapper, never()).toClientResponse(any(ClientEntity.class));
    }

    @Test
    void getClients_shouldThrowException_whenPageIsNegative() {

        assertThrows(IllegalArgumentException.class,
                () -> clientService.getClients(-1, 10, null, null));

        verify(clientRepository, never()).findAllByFilters(isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getClients_shouldThrowException_whenSizeIsNegative() {

        assertThrows(IllegalArgumentException.class,
                () -> clientService.getClients(1, -1, null, null));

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

        when(clientRepository.getClientEntityById(uuid)).thenReturn(Optional.of(clientEntity));

        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(clientMapper.toClientResponse(clientEntity))
                .thenReturn(new ClientResponse());

        PutClientRequest putClientRequest = new PutClientRequest()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов")
                .documentNumber("2222222");

        doAnswer(invocation -> {
            PutClientRequest request = invocation.getArgument(0);
            ClientEntity entity = invocation.getArgument(1);
            entity.setFullName("Кириллов Кирилл");
            entity.setDocumentNumber(request.getDocumentNumber());
            return null;
        }).when(mapStructMapper).updateClient(putClientRequest, clientEntity);

        ClientResponse response = clientService.putClient(uuid, putClientRequest);

        assertNotNull(response);
        assertEquals("Кириллов Кирилл", clientEntity.getFullName());
        assertEquals("2222222", clientEntity.getDocumentNumber());

        verify(clientRepository).save(clientEntity);
        verify(clientMapper).toClientResponse(clientEntity);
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
                () -> clientService.putClient(uuid, putClientRequest));

        verify(clientRepository, never()).save(any(ClientEntity.class));
        verify(clientMapper, never()).toClientResponse(any(ClientEntity.class));
        verify(clientRepository).getClientEntityById(uuid);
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

        when(clientRepository.getClientEntityById(uuid)).thenReturn(Optional.of(clientEntity));

        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(clientMapper.toClientResponse(clientEntity))
                .thenReturn(new ClientResponse());

        PutClientRequest putClientRequest = new PutClientRequest()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов")
                .documentNumber("2222222");

        doAnswer(invocation -> {
            PutClientRequest request = invocation.getArgument(0);
            ClientEntity entity = invocation.getArgument(1);
            entity.setFullName("Кириллов Кирилл");
            entity.setDocumentNumber(request.getDocumentNumber());
            return null;
        }).when(mapStructMapper).updateClient(putClientRequest, clientEntity);

        ClientResponse response = clientService.putClient(uuid, putClientRequest);

        assertNotNull(response);
        assertEquals(ClientStatus.ACTIVE, clientEntity.getStatus());

        verify(clientRepository, times(1)).save(clientEntity);
        verify(clientMapper,times(1)).toClientResponse(clientEntity);
    }
}



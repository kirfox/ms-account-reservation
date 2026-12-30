package com.example.msaccountreservation.controller;

import com.example.msaccountreservation.exception.ClientAlreadyExistsException;
import com.example.msaccountreservation.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.*;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientControllerTest {

    @Mock
    private ClientService clientService;

    @InjectMocks
    private ClientController clientController;

    @Test
    void createClient_shouldThrowException_whenClientAlreadyExists() {
        CreateClientRequest request = new CreateClientRequest()
                .mdmId(123L);

        when(clientService.createClient(request))
                .thenThrow(new ClientAlreadyExistsException("test"));

        assertThrows(
                ClientAlreadyExistsException.class,
                () -> clientController.createClient(request)
        );

        verify(clientService).createClient(request);
    }

    @Test
    void createClient_shouldReturnClient_whenRequestIsValid() {

        CreateClientRequest request = new CreateClientRequest()
                .mdmId(123L)
                .firstName("Ivan")
                .lastName("Ivanov");

        ClientResponse expectedResponse = new ClientResponse()
                .mdmId(123L)
                .firstName("Ivan")
                .lastName("Ivanov")
                .status(ClientResponse.StatusEnum.ACTIVE);

        when(clientService.createClient(request)).thenReturn(expectedResponse);

        ResponseEntity<ClientResponse> response =
                clientController.createClient(request);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());

        verify(clientService).createClient(request);
    }

    @Test
    void getClient_shouldReturnClient_whenClientExists() {
        UUID uuid = UUID.randomUUID();

        ClientDetailsResponse expectedResponse = new ClientDetailsResponse()
                .mdmId(123L)
                .firstName("Ivan")
                .lastName("Ivanov")
                .status(ClientDetailsResponse.StatusEnum.ACTIVE);

        when(clientService.getClient(uuid)).thenReturn(expectedResponse);

        ResponseEntity<ClientDetailsResponse> response = clientController.getClient(uuid);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());

        verify(clientService).getClient(uuid);
    }

    @Test
    void deleteClient_shouldReturnNoContent_whenClientExists() {
        UUID uuid = UUID.randomUUID();

        ResponseEntity<Void> response = clientController.deleteClient(uuid);

        assertEquals(204, response.getStatusCode().value());
        assertNull(response.getBody());

        verify(clientService).deleteClient(uuid);
    }

    @Test
    void existsClient_shouldReturnTrue_whenClientExists() {
        UUID uuid = UUID.randomUUID();

        ExistsClient200Response expectedResponse = new ExistsClient200Response()
                .exists(true)
                .clientId(uuid);

        when(clientService.existsClient(uuid)).thenReturn(expectedResponse);

        ResponseEntity<ExistsClient200Response> response = clientController.existsClient(uuid);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());

        verify(clientService).existsClient(uuid);
    }

    @Test
    void getClients_shouldReturnClients_whenClientsExist() {

        ClientPageResponse pageResponse = new ClientPageResponse();

        when(clientService.getClients(0, 10, null, null))
                .thenReturn(pageResponse);

        ResponseEntity<ClientPageResponse> response =
                clientController.getClients(0, 10, null, null);

        assertEquals(200, response.getStatusCode().value());
        assertSame(pageResponse, response.getBody());

        verify(clientService).getClients(0,10,null,null);
    }

    @Test
    void putClient_shouldUpdateClient_whenClientExists() {
        UUID uuid = UUID.randomUUID();

        PutClientRequest putClientRequest = new PutClientRequest()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов");

        ClientResponse expectedResponse = new ClientResponse()
                .firstName("Кирилл")
                .middleName(null)
                .lastName("Кириллов");

        when(clientService.putClient(uuid, putClientRequest)).thenReturn(expectedResponse);

        ResponseEntity<ClientResponse> response = clientController.putClient(uuid, putClientRequest);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());

        verify(clientService).putClient(uuid, putClientRequest);
    }
}

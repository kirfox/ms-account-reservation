package com.example.msaccountreservation.controller;

import com.example.msaccountreservation.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.openapitools.api.ClientsApi;
import org.openapitools.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ClientController implements ClientsApi {

    private final ClientService clientService;

    @Override
    public ResponseEntity<ClientResponse> createClient(CreateClientRequest createClientRequest) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clientService.createClient(createClientRequest));
    }

    @Override
    public ResponseEntity<Void> deleteClient(UUID clientId) {
        clientService.deleteClient(clientId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ExistsClient200Response> existsClient(UUID clientId) {
        return ResponseEntity.ok()
                .body(clientService.existsClient(clientId));
    }

    @Override
    public ResponseEntity<ClientDetailsResponse> getClient(UUID clientId) {
        return ResponseEntity.ok()
                .body(clientService.getClient(clientId));
    }

    @Override
    public ResponseEntity<ClientPageResponse> getClients(Integer page, Integer size, @Nullable String lastName, @Nullable Long mdmId) {
        return ResponseEntity.ok(clientService.getClients(page, size, lastName, mdmId));
    }

    @Override
    public ResponseEntity<ClientResponse> putClient(UUID clientId, PutClientRequest putClientRequest) {
        return ResponseEntity.ok()
                .body(clientService.putClient(clientId, putClientRequest));
    }
}

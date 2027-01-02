package com.example.msaccountreservation.controller;

import com.example.msaccountreservation.dto.ClientSummaryResponse;
import com.example.msaccountreservation.service.ClientReportService;
import com.example.msaccountreservation.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.openapitools.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final ClientReportService clientReportService;

    @PostMapping("/clients")
    public ResponseEntity<ClientResponse> createClient(@RequestBody CreateClientRequest createClientRequest) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clientService.createClient(createClientRequest));
    }


    @DeleteMapping("/clients/{clientId}")
    public ResponseEntity<Void> deleteClient(@PathVariable UUID clientId) {
        clientService.deleteClient(clientId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/clients/{clientId}/exists")
    public ResponseEntity<ExistsClient200Response> existsClient(@PathVariable UUID clientId) {
        return ResponseEntity.ok()
                .body(clientService.existsClient(clientId));
    }

    @GetMapping("/clients/{clientId}")
    public ResponseEntity<ClientDetailsResponse> getClient(@PathVariable UUID clientId) {
        return ResponseEntity.ok()
                .body(clientService.getClient(clientId));
    }

    @GetMapping("/clients")
    public ResponseEntity<ClientPageResponse> getClients(@RequestParam(defaultValue = "0") Integer page,
                                                         @RequestParam(defaultValue = "20") Integer size,
                                                         @RequestParam(required = false) String lastName,
                                                         @RequestParam(required = false) Long mdmId) {
        return ResponseEntity.ok(clientService.getClients(page, size, lastName, mdmId));
    }

    @PutMapping("/clients/{clientId}")
    public ResponseEntity<ClientResponse> putClient(@PathVariable UUID clientId,
                                                    @RequestBody PutClientRequest putClientRequest) {
        return ResponseEntity.ok()
                .body(clientService.putClient(clientId, putClientRequest));
    }

    @GetMapping("/clients/{clientId}/summary")
    public ResponseEntity<CompletableFuture<ClientSummaryResponse>> getSummary(@PathVariable UUID clientId) {
        return ResponseEntity.ok()
                .body(clientReportService.getClientSummary(clientId));
    }
}

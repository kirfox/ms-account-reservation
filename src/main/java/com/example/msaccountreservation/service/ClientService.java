package com.example.msaccountreservation.service;

import org.openapitools.model.*;

import java.util.UUID;

public interface ClientService {

    ClientResponse createClient(CreateClientRequest request);

    void deleteClient(UUID clientId);

    ExistsClient200Response existsClient(UUID clientId);

    ClientDetailsResponse getClient(UUID clientId);

    ClientPageResponse getClients(
            Integer page,
            Integer size,
            String lastName,
            Long mdmId
    );

    ClientResponse putClient(UUID clientId, PutClientRequest request);
}

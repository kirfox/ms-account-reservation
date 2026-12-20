package com.example.msaccountreservation.controller;

import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientStatus;
import com.example.msaccountreservation.exception.ClientAlreadyExistsException;
import com.example.msaccountreservation.exception.ClientNotFoundException;
import com.example.msaccountreservation.mapper.ClientMapper;
import com.example.msaccountreservation.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.openapitools.api.ClientsApi;
import org.openapitools.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequiredArgsConstructor
public class ClientController implements ClientsApi {

    private final ClientMapper clientMapper;
    private final ClientRepository clientRepository;

    @Override
    public ResponseEntity<ClientResponse> createClient(CreateClientRequest createClientRequest) {

        if (clientRepository.existsByMdmCode(createClientRequest.getMdmId())) {
            throw new ClientAlreadyExistsException("Клиент с таким mdmId уже существует");
        }

        String fullName = String.join(" ",
                createClientRequest.getLastName(),
                createClientRequest.getFirstName());

        if (createClientRequest.getMiddleName() != null) {
            fullName = fullName + " " + createClientRequest.getMiddleName();
        }

        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setFullName(fullName);
        clientEntity.setMdmCode(createClientRequest.getMdmId());
        clientEntity.setStatus(ClientStatus.ACTIVE);
        clientEntity.setDocumentNumber(createClientRequest.getDocumentNumber());
        clientEntity.setDocumentSeries(createClientRequest.getDocumentSeries());
        clientEntity.setDocumentType(createClientRequest.getDocumentType());
        clientEntity.setClientType(createClientRequest.getClientType());
        clientEntity.setCitizenship(createClientRequest.getCitizenship());

        ClientEntity savedClient = clientRepository.save(clientEntity);

        ClientResponse clientResponse = new ClientResponse()
                .id(savedClient.getId())
                .mdmId(savedClient.getMdmCode())
                .firstName(createClientRequest.getFirstName())
                .lastName(createClientRequest.getLastName())
                .middleName(createClientRequest.getMiddleName())
                .status(ClientResponse.StatusEnum.valueOf(savedClient.getStatus().name()))
                .createdAt(savedClient.getCreatedAt())
                .updatedAt(savedClient.getUpdatedAt());

        return ResponseEntity.status(HttpStatus.CREATED).body(clientResponse);
    }

    @Override
    public ResponseEntity<Void> deleteClient(UUID clientId) {

        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId);
        if (clientEntity == null) throw new ClientNotFoundException("Клиент не найден");

        clientEntity.setStatus(ClientStatus.DELETED);
        clientRepository.save(clientEntity);

        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ExistsClient200Response> existsClient(UUID clientId) {

        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId);

        if (clientEntity == null) {
            return ResponseEntity.status(HttpStatus.OK).body(new ExistsClient200Response()
                    .exists(false)
                    .clientId(clientId)
            );
        }

        ExistsClient200Response existsClient200Response = new ExistsClient200Response()
                    .exists(true)
                    .clientId(clientEntity.getId())
                    .status(ExistsClient200Response.StatusEnum.valueOf(clientEntity.getStatus().name()));

        return ResponseEntity.status(HttpStatus.OK).body(existsClient200Response);
    }

    @Override
    public ResponseEntity<ClientDetailsResponse> getClient(UUID clientId) {

        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId);
        if (clientEntity == null) throw new ClientNotFoundException("Клиент не найден");

        ClientDetailsResponse clientResponse = clientMapper.toClientDetailsResponse(clientEntity);

        return ResponseEntity.status(HttpStatus.OK).body(clientResponse);
    }

    @Override
    public ResponseEntity<ClientPageResponse> getClients(Integer page, Integer size, @Nullable String lastName, @Nullable Long mdmId) {

        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Некорректные параметры пагинации");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<ClientEntity> clients = clientRepository.findAllByFilters(lastName, mdmId, pageable);

        ClientPageResponsePageable responsePageable = new ClientPageResponsePageable()
                .pageNumber(clients.getNumber())
                .pageSize(clients.getSize())
                .totalElements(clients.getTotalElements())
                .totalPages(clients.getTotalPages());

        List<ClientResponse> responsesClients = clients.getContent()
                .stream().map(clientMapper::toClientResponse).toList();

        ClientPageResponse clientPageResponse = new ClientPageResponse()
                .content(responsesClients)
                .pageable(responsePageable);

        return ResponseEntity.ok(clientPageResponse);
    }

    @Override
    public ResponseEntity<ClientResponse> putClient(UUID clientId, PutClientRequest putClientRequest) {

        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId);
        if (clientEntity == null) throw new ClientNotFoundException("Клиент не найден");

        String fullName = Stream.of(
                        putClientRequest.getLastName(),
                        putClientRequest.getFirstName(),
                        putClientRequest.getMiddleName()
                )
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));

        clientEntity.setFullName(fullName);

        if (putClientRequest.getStatus() != null) clientEntity
                .setStatus(ClientStatus.valueOf(putClientRequest.getStatus().name()));
        if (putClientRequest.getDocumentNumber() != null) clientEntity.setDocumentNumber(putClientRequest.getDocumentNumber());
        if (putClientRequest.getDocumentSeries() != null) clientEntity.setDocumentSeries(putClientRequest.getDocumentSeries());
        if (putClientRequest.getDocumentType() != null) clientEntity.setDocumentType(putClientRequest.getDocumentType());
        if (putClientRequest.getClientType() != null) clientEntity.setClientType(putClientRequest.getClientType());
        if (putClientRequest.getCitizenship() != null) clientEntity.setCitizenship(putClientRequest.getCitizenship());

        clientRepository.save(clientEntity);

        ClientResponse clientResponse = clientMapper.toClientResponse(clientEntity);

        return ResponseEntity.status(HttpStatus.OK).body(clientResponse);
    }
}

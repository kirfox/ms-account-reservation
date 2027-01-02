package com.example.msaccountreservation.service;

import com.example.msaccountreservation.dto.ClientChangedEvent;
import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientEventType;
import com.example.msaccountreservation.enums.ClientStatus;
import com.example.msaccountreservation.exception.ClientAlreadyExistsException;
import com.example.msaccountreservation.exception.ClientHasActiveAccountsException;
import com.example.msaccountreservation.exception.ClientNotFoundException;
import com.example.msaccountreservation.mapper.ClientMapper;
import com.example.msaccountreservation.mapper.MapStructMapper;
import com.example.msaccountreservation.repository.AccountRepository;
import com.example.msaccountreservation.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.openapitools.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientMapper clientMapper;
    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;
    private final MapStructMapper mapStructMapper;
    private final ClientEventProducer clientEventProducer;

    private ClientChangedEvent createEvent(UUID clientId, ClientEventType eventType) {

        ClientChangedEvent event = new ClientChangedEvent();

        event.setClientId(clientId);
        event.setEventId(UUID.randomUUID());
        event.setEventType(eventType);
        event.setTimestamp(Instant.now());

        return event;
    }

    @Override
    public ClientResponse createClient(CreateClientRequest request) {

        if (clientRepository.existsByMdmCode(request.getMdmId())) {
            throw new ClientAlreadyExistsException("Клиент с таким mdmId уже существует");
        }

        ClientEntity clientEntity = clientMapper.toEntity(request);
        ClientEntity savedClient = clientRepository.save(clientEntity);

        clientEventProducer.send(createEvent(savedClient.getId(), ClientEventType.CREATED));

        return clientMapper.toClientResponse(savedClient);
    }

    @Transactional
    @Override
    public void deleteClient(UUID clientId) {
        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Клиент не найден"));

        if (accountRepository.existsByClientIdAndStatus_Name(clientId, "CREATED"))
            throw new ClientHasActiveAccountsException("У клиента есть активные счета");

        clientEntity.setStatus(ClientStatus.DELETED);
        clientRepository.save(clientEntity);

        clientEventProducer.send(createEvent(clientEntity.getId(), ClientEventType.DELETED));
    }

    @Override
    public ExistsClient200Response existsClient(UUID clientId) {
        Optional<ClientEntity> clientOptional = clientRepository.getClientEntityById(clientId);

        if (clientOptional.isEmpty()) {
            return new ExistsClient200Response()
                    .exists(false)
                    .clientId(clientId);
        }

        ClientEntity clientEntity = clientOptional.get();

        return new ExistsClient200Response()
                .exists(true)
                .clientId(clientEntity.getId())
                .status(ExistsClient200Response.StatusEnum.valueOf(clientEntity.getStatus().name()));
    }

    @Override
    public ClientDetailsResponse getClient(UUID clientId) {
        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Клиент не найден"));

        return clientMapper.toClientDetailsResponse(clientEntity);
    }

    @Override
    public ClientPageResponse getClients(Integer page, Integer size, String lastName, Long mdmId) {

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

        return new ClientPageResponse()
                .content(responsesClients)
                .pageable(responsePageable);
    }

    @Override
    public ClientResponse putClient(UUID clientId, PutClientRequest request) {
        ClientEntity clientEntity = clientRepository.getClientEntityById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Клиент не найден"));

        String fullName = Stream.of(
                        request.getLastName(),
                        request.getFirstName(),
                        request.getMiddleName()
                )
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));

        clientEntity.setFullName(fullName);

        mapStructMapper.updateClient(request, clientEntity);

        ClientEntity savedClient = clientRepository.save(clientEntity);

        clientEventProducer.send(createEvent(savedClient.getId(), ClientEventType.UPDATED));

        return clientMapper.toClientResponse(savedClient);
    }
}

package com.example.msaccountreservation.mapper;

import com.example.msaccountreservation.entity.ClientEntity;
import com.example.msaccountreservation.enums.ClientStatus;
import org.openapitools.model.ClientDetailsResponse;
import org.openapitools.model.ClientResponse;
import org.openapitools.model.CreateClientRequest;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ClientMapper {

    private String[] splitFullName(String fullName) {

        String[] fullNameArr = fullName.trim().split("\\s+");

        if (fullNameArr.length < 2 || fullNameArr.length > 3) {
            throw new IllegalStateException("Некорректный формат ФИО клиента");
        }
        return fullNameArr;
    }

    public ClientResponse toClientResponse(ClientEntity entity) {

        String[] fullName = splitFullName(entity.getFullName());
        return new ClientResponse()
                .id(entity.getId())
                .mdmId(entity.getMdmCode())
                .firstName(fullName[1])
                .lastName(fullName[0])
                .middleName(fullName.length == 3 ? fullName[2] : null)
                .status(ClientResponse.StatusEnum.valueOf(entity.getStatus().name()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt());
    }

    public ClientDetailsResponse toClientDetailsResponse(ClientEntity entity) {

        String[] fullName = splitFullName(entity.getFullName());
        return new ClientDetailsResponse()
                .id(entity.getId())
                .mdmId(entity.getMdmCode())
                .firstName(fullName[1])
                .lastName(fullName[0])
                .middleName(fullName.length == 3 ? fullName[2] : null)
                .status(ClientDetailsResponse.StatusEnum.valueOf(entity.getStatus().name()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .hasAccounts(false);
    }

    public ClientEntity toEntity(CreateClientRequest request) {

        String fullName = Stream.of(
                        request.getLastName(),
                        request.getFirstName(),
                        request.getMiddleName()
                )
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));

        ClientEntity clientEntity = new ClientEntity();
        clientEntity.setFullName(fullName);
        clientEntity.setMdmCode(request.getMdmId());
        clientEntity.setStatus(ClientStatus.ACTIVE);
        clientEntity.setDocumentNumber(request.getDocumentNumber());
        clientEntity.setDocumentSeries(request.getDocumentSeries());
        clientEntity.setDocumentType(request.getDocumentType());
        clientEntity.setClientType(request.getClientType());
        clientEntity.setCitizenship(request.getCitizenship());
        return clientEntity;
    }
}

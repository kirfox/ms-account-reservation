package com.example.msaccountreservation.mapper;

import com.example.msaccountreservation.entity.ClientEntity;
import org.openapitools.model.ClientDetailsResponse;
import org.openapitools.model.ClientResponse;
import org.springframework.stereotype.Component;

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
}

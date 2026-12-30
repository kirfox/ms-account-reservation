package com.example.msaccountreservation.mapper;

import com.example.msaccountreservation.entity.ClientEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.openapitools.model.PutClientRequest;

@Mapper(componentModel = "spring")
public interface MapStructMapper {
    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    void updateClient(
            PutClientRequest request,
            @MappingTarget ClientEntity clientEntity
    );
}

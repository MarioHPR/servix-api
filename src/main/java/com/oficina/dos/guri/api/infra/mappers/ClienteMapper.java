package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.Cliente;
import com.oficina.dos.guri.api.model.ClienteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClienteMapper {
    Cliente toDto(ClienteEntity entity);

    @Mapping(target = "id", ignore = true)
    ClienteEntity toEntity(Cliente dto);

    List<Cliente> toDtoList(List<ClienteEntity> entities);
}

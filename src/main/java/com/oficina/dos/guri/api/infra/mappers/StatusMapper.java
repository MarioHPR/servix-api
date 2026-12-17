package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.StatusDTO;
import com.oficina.dos.guri.api.model.StatusEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StatusMapper {

    StatusDTO toDto(StatusEntity entity);
    List<StatusDTO> toDtoList(List<StatusEntity> entities);
}

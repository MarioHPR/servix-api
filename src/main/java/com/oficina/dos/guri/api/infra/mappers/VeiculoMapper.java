package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.request.VeiculoRequest;
import com.oficina.dos.guri.api.dto.response.VeiculoResponse;
import com.oficina.dos.guri.api.model.VeiculoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VeiculoMapper {

    @Mapping(target = "idVeiculo", source = "id")
    VeiculoResponse toDto(VeiculoEntity entity);

    @Mapping(target = "id", ignore = true)
    VeiculoEntity toEntity(VeiculoRequest request);

    List<VeiculoResponse> toDtoList(List<VeiculoEntity> entities);
}

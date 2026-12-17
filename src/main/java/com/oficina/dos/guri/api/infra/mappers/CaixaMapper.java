package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.request.CaixaRequest;
import com.oficina.dos.guri.api.dto.response.CaixaResponse;
import com.oficina.dos.guri.api.model.CaixaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CaixaMapper {
    @Mapping(target = "data", source = "dataMovimentacao")
    CaixaResponse toDto(CaixaEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataMovimentacao", source = "data")
    CaixaEntity toEntity(CaixaRequest dto);

    List<CaixaResponse> toDtoList(List<CaixaEntity> entities);
}

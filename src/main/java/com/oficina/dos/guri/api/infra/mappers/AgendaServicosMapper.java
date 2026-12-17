package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.request.AgendaServicoRequest;
import com.oficina.dos.guri.api.dto.response.AgendaServicoResponse;
import com.oficina.dos.guri.api.model.AgendaServicosEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgendaServicosMapper {
    AgendaServicoResponse toDto(AgendaServicosEntity entity);
    @Mapping(target = "flgFinalizado", ignore = true)
    @Mapping(target = "id", ignore = true)
    AgendaServicosEntity toEntity(AgendaServicoRequest dto);
    List<AgendaServicoResponse> toDtoList(List<AgendaServicosEntity> entities);
}

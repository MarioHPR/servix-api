package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.request.CustoServicoRequest;
import com.oficina.dos.guri.api.dto.response.CustoServicoResponse;
import com.oficina.dos.guri.api.model.CustoServicoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CustoServicoMapper {
    CustoServicoResponse toDto(CustoServicoEntity entity);

    @Mapping(target = "id", ignore = true)
    CustoServicoEntity toEntity(CustoServicoRequest dto);

    List<CustoServicoResponse> toDtoList(List<CustoServicoEntity> entities);
}

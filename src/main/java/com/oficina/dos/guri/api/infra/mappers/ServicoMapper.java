package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.request.ServicoRequest;
import com.oficina.dos.guri.api.dto.response.ServicoResponse;
import com.oficina.dos.guri.api.model.ServicoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ServicoMapper {

    @Mapping(target = "idServico", source = "id")
    ServicoResponse toDto(ServicoEntity entity);

    List<ServicoResponse> toDtoList(List<ServicoEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "idStatus", ignore = true)
    @Mapping(target = "idCliente", source = "cliente.id")
    @Mapping(target = "idVeiculo", source = "veiculo.idVeiculo")
    ServicoEntity toEntity(ServicoRequest request);
}

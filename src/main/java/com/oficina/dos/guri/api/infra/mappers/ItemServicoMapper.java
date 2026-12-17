package com.oficina.dos.guri.api.infra.mappers;

import com.oficina.dos.guri.api.dto.request.ItemServicoRequest;
import com.oficina.dos.guri.api.dto.response.ItensServicoResponse;
import com.oficina.dos.guri.api.model.ItemServicoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ItemServicoMapper {
    @Mapping(target = "quantidade", source = "qtd")
    @Mapping(target = "valorUnidade", source = "valorUnitario")
    ItensServicoResponse toDto(ItemServicoEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "idServico", ignore = true)
    @Mapping(target = "qtd", source = "quantidade")
    @Mapping(target = "valorUnitario", source = "valorUnidade")
    ItemServicoEntity toEntity(ItemServicoRequest dto);

    List<ItensServicoResponse> toDtoList(List<ItemServicoEntity> entities);
    List<ItemServicoEntity> toEntityList(List<ItemServicoRequest> dtos);

}

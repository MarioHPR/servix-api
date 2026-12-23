package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.ItemServicoRequest;
import com.oficina.dos.guri.api.dto.response.ItensServicoResponse;
import com.oficina.dos.guri.api.infra.mappers.ItemServicoMapper;
import com.oficina.dos.guri.api.model.ItemServicoEntity;
import com.oficina.dos.guri.api.repository.ItemServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServicoService {

    private final ItemServicoRepository itemServicoRepository;
    private final ItemServicoMapper itemServicoMapper;

    public void deleteItemServico(Long id) {
        getItemServico(id);
        itemServicoRepository.deleteById(id);
    }

    public ItensServicoResponse buscarItemServico(Long id) {
        ItemServicoEntity itemServico = getItemServico(id);
        return itemServicoMapper.toDto(itemServico);
    }

    public List<ItensServicoResponse> buscarItensServico(Long idServico) {
        List<ItemServicoEntity> itensServico = itemServicoRepository.findAllByIdServico(idServico);
        return itemServicoMapper.toDtoList(itensServico);
    }

    public void deletarItensServico(Long idServico) {
        itemServicoRepository.deleteAllByIdServico(idServico);
    }

    public void salvarTodosItens(Long idServico, List<ItemServicoRequest> itensServicoRequest) {
        List<ItemServicoEntity> itensServicoEntities = itemServicoMapper.toEntityList(itensServicoRequest);
        itensServicoEntities.forEach(item -> item.setIdServico(idServico));
        itemServicoRepository.saveAll(itensServicoEntities);
    }

    public void substituirTodosItens(Long idServico, List<ItemServicoRequest> itensServicoRequest) {
        itemServicoRepository.deleteAll(itemServicoRepository.findAllByIdServico(idServico));
        salvarTodosItens(idServico, itensServicoRequest);
    }

    public ItensServicoResponse salvarItemServico(ItemServicoRequest itemServicoResponse) {
        ItemServicoEntity itemServicoEntity = itemServicoMapper.toEntity(itemServicoResponse);
        ItemServicoEntity savedItemServico = itemServicoRepository.save(itemServicoEntity);
        return itemServicoMapper.toDto(savedItemServico);
    }

    public ItensServicoResponse atualizarItemServico(Long id, ItemServicoRequest itemServicoRequest) {
        getItemServico(id);
        ItemServicoEntity itemAtualizado = itemServicoMapper.toEntity(itemServicoRequest);
        itemAtualizado.setIdServico(id);
        itemAtualizado = itemServicoRepository.save(itemAtualizado);
        return itemServicoMapper.toDto(itemAtualizado);
    }

    public void deletarItemServico(Long id) {
        getItemServico(id);
        itemServicoRepository.deleteById(id);
    }

    private ItemServicoEntity getItemServico(Long id) {
        return itemServicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item de serviço não encontrado com o ID: " + id));
    }
}

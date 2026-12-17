package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.VeiculoRequest;
import com.oficina.dos.guri.api.dto.response.VeiculoResponse;
import com.oficina.dos.guri.api.infra.mappers.VeiculoMapper;
import com.oficina.dos.guri.api.model.VeiculoEntity;
import com.oficina.dos.guri.api.repository.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final VeiculoMapper veiculoMapper;

    public VeiculoResponse cadastrarVeiculoParaCliente(Long idCliente, VeiculoRequest request) {
        VeiculoEntity veiculoEntity = veiculoMapper.toEntity(request);
        veiculoEntity.setClientId(idCliente);
        veiculoEntity = veiculoRepository.save(veiculoEntity);
        return veiculoMapper.toDto(veiculoEntity);
    }

    public VeiculoResponse atualizarVeiculo(Long id, VeiculoRequest request) {
        VeiculoEntity veiculoEntity = buscarPorId(id);
        VeiculoEntity veiculoAtualizado = veiculoMapper.toEntity(request);
        veiculoAtualizado.setId(veiculoEntity.getId());
        veiculoAtualizado.setClientId(veiculoEntity.getClientId());
        veiculoRepository.save(veiculoAtualizado);
        return veiculoMapper.toDto(veiculoAtualizado);
    }

    public void deletarVeiculo(Long id) {
        VeiculoEntity veiculoEntity = buscarPorId(id);
        veiculoRepository.delete(veiculoEntity);
    }

    public VeiculoResponse buscarVeiculoPorId(Long id) {
        VeiculoEntity veiculoEntity = buscarPorId(id);
        return veiculoMapper.toDto(veiculoEntity);
    }

    private VeiculoEntity buscarPorId(Long id) {
        return veiculoRepository.findById(id).orElseThrow(() -> new RuntimeException("Veículo não encontrado"));
    }

    public List<VeiculoResponse> listarVeiculos(Long idCliente) {
        List<VeiculoEntity> veiculos = veiculoRepository.findAllByClientId(idCliente);
        return veiculoMapper.toDtoList(veiculos);
    }
}

package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.StatusDTO;
import com.oficina.dos.guri.api.infra.mappers.StatusMapper;
import com.oficina.dos.guri.api.model.StatusEntity;
import com.oficina.dos.guri.api.repository.StatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatusService {
    private final StatusRepository statusRepository;
    private final StatusMapper statusMapper;

    public List<StatusDTO> getAllStatus() {
        List<StatusEntity> statusEntities = statusRepository.findAll();
        return statusMapper.toDtoList(statusEntities);
    }

    public StatusEntity buscarPorCodigo(String codigo) {
        return statusRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RuntimeException("Status não encontrado para o código: " + codigo));
    }

    public StatusDTO buscarPorId(Long id) {
        StatusEntity status = statusRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Status não encontrado com ID: " + id));
        return statusMapper.toDto(status);
    }
}

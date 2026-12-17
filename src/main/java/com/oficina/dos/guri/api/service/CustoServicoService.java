package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.CustoServicoRequest;
import com.oficina.dos.guri.api.dto.response.CustoServicoResponse;
import com.oficina.dos.guri.api.infra.mappers.CustoServicoMapper;
import com.oficina.dos.guri.api.model.CustoServicoEntity;
import com.oficina.dos.guri.api.repository.CustoServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustoServicoService {

    private final CustoServicoRepository custoServicoRepository;
    private final CustoServicoMapper custoServicoMapper;

    public CustoServicoResponse criarNovoCustoServico(CustoServicoRequest request) {
        CustoServicoEntity custoServicoEntity = converterParaEntidade(request);
        custoServicoEntity = custoServicoRepository.save(custoServicoEntity);
        return custoServicoMapper.toDto(custoServicoEntity);
    }

    public void deletarCustoServico(Long id) {
        custoServicoRepository.deleteById(id);
    }

    public void atualizarCustoServico(Long id, CustoServicoRequest request) {
        buscarPorId(id);
        CustoServicoEntity custoAtualizado = converterParaEntidade(request);
        custoAtualizado.setId(id);
        custoServicoRepository.save(custoAtualizado);
    }

    public CustoServicoResponse buscarCustoServicoPorId(Long id) {
        CustoServicoEntity custoServicoEntity = buscarPorId(id);
        return custoServicoMapper.toDto(custoServicoEntity);
    }

    public List<CustoServicoResponse> listarCustosServicos(String filtroServico) {
        Sort ordenacao = Sort.by(Sort.Direction.ASC, "servico");
        List<CustoServicoEntity> custosServicos = filtroServico == null || filtroServico.isBlank()
                ? custoServicoRepository.findAll(ordenacao)
                : custoServicoRepository.findByServicoContainingIgnoreCase(filtroServico, ordenacao);
        return custoServicoMapper.toDtoList(custosServicos);
    }

    private CustoServicoEntity converterParaEntidade(CustoServicoRequest request) {
        return custoServicoMapper.toEntity(request);
    }

    private CustoServicoEntity buscarPorId(Long id) {
        return custoServicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Custo de serviço não encontrado"));
    }
}

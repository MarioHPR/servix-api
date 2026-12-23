package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.AgendaServicoRequest;
import com.oficina.dos.guri.api.dto.response.AgendaServicoResponse;
import com.oficina.dos.guri.api.infra.mappers.AgendaServicosMapper;
import com.oficina.dos.guri.api.model.AgendaServicosEntity;
import com.oficina.dos.guri.api.repository.AgendaServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgendaServicoService {

    private final AgendaServicoRepository agendaServicoRepository;
    private final AgendaServicosMapper agendaServicosMapper;

    public void criarNovaAgendaServico(AgendaServicoRequest request) {
        AgendaServicosEntity agendaServicoEntity = converterParaEntidade(request);
        agendaServicoEntity.setFlgFinalizado(false);
        agendaServicoRepository.saveAndFlush(agendaServicoEntity);
    }

    public void deletarAgendaServico(Long id) {
        agendaServicoRepository.deleteById(id);
    }

    public void deletarAgendaServicoPorServico(Long idServico) {
        agendaServicoRepository.findByIdServico(idServico)
                .ifPresent(agendaServicoRepository::delete);
    }

    public void atualizarStatusAgendaServico(Long idServico, boolean flgFinalizado) {
        AgendaServicosEntity agendaServico = buscarPorIdServico(idServico);
        agendaServico.setFlgFinalizado(flgFinalizado);
        agendaServicoRepository.save(agendaServico);
    }

    public void atualizarAgendaServico(Long idServico, AgendaServicoRequest request) {
        AgendaServicosEntity agendaAtualizado = buscarPorIdServico(idServico);
        agendaAtualizado.setDataHora(request.getDataHora());
        agendaAtualizado.setTipoServico(request.getTipoServico());
        agendaServicoRepository.save(agendaAtualizado);
    }

    public List<AgendaServicoResponse> buscarServicosMes(LocalDate data) {
        List<AgendaServicosEntity> servicos = agendaServicoRepository.findByDataHoraBetween(
                data.withDayOfMonth(1).atStartOfDay(),
                data.withDayOfMonth(data.lengthOfMonth()).atTime(23, 59, 59)
        );
        return agendaServicosMapper.toDtoList(servicos);
    }

    private AgendaServicosEntity buscarPorId(Long id) {
        return agendaServicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agenda de serviço não encontrada"));
    }

    private AgendaServicosEntity buscarPorIdServico(Long id) {
        return agendaServicoRepository.findByIdServico(id)
                .orElseThrow(() -> new IllegalArgumentException("Serviço não encontrado"));
    }

    private AgendaServicosEntity converterParaEntidade(AgendaServicoRequest request) {
        return agendaServicosMapper.toEntity(request);
    }
}

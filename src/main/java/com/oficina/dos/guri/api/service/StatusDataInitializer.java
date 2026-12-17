package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.infra.enums.SituacaoServico;
import com.oficina.dos.guri.api.model.StatusEntity;
import com.oficina.dos.guri.api.repository.StatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class StatusDataInitializer implements ApplicationRunner {

    private final StatusRepository statusRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (SituacaoServico situacao : SituacaoServico.values()) {
            if (statusRepository.findByCodigo(situacao.getCodigo()).isEmpty()) {
                StatusEntity status = new StatusEntity();
                status.setCodigo(situacao.getCodigo());
                status.setDescricao(situacao.getDescricao());
                statusRepository.save(status);
            }
        }
    }
}

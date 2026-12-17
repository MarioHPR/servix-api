package com.oficina.dos.guri.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AgendaItemResponse {
    private Long idServico;
    private String tipoServico;
    private LocalDateTime data;
    private String clienteNome;
    private String veiculoDescricao;
    private String statusCodigo;
    private String statusDescricao;
    private String descricao;
}

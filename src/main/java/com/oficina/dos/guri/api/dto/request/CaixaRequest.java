package com.oficina.dos.guri.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CaixaRequest {
    private BigDecimal valor;
    private String descricao;
    private LocalDateTime data;
    private String tipoMovimentacao;
    private Long idServico;
}

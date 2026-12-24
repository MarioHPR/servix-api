package com.oficina.dos.guri.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CaixaResponse {
    private Long id;
    private BigDecimal valor;
    private String descricao;
    private LocalDateTime data;
    private String tipoMovimentacao;
    private Long idServico;
}

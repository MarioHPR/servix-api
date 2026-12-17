package com.oficina.dos.guri.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AgendaServicoResponse {
    private Long id;
    private Long idServico;
    private String descricao;
    private Integer quantidade;
    private BigDecimal valorUnidade;
    private BigDecimal valorTotal;
}

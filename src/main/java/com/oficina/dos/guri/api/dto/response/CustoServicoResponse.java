package com.oficina.dos.guri.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CustoServicoResponse {
    private Long id;
    private String servico;
    private String observacao;
    private BigDecimal valor;
}

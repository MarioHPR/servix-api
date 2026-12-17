package com.oficina.dos.guri.api.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CustoServicoRequest {
    private String servico;
    private String observacao;
    private BigDecimal valor;
}

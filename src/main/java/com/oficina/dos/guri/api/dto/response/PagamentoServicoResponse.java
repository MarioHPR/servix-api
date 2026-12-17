package com.oficina.dos.guri.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class PagamentoServicoResponse {
    private String statusCodigo;
    private String formaPagamento;
    private BigDecimal valorRecebido;
    private BigDecimal valorAplicado;
    private BigDecimal troco;
    private BigDecimal saldoDevedor;
}

package com.oficina.dos.guri.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class SaldoPagamentoResponse {
    private BigDecimal valorTotal;
    private BigDecimal valorPago;
    private BigDecimal saldoDevedor;
}

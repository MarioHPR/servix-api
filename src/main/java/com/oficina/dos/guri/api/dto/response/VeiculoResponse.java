package com.oficina.dos.guri.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VeiculoResponse {
    private Long idVeiculo;
    private String placa;
    private String marca;
    private String modelo;
    private String anoModelo;
    private String anoFabricacao;
    private String cor;
    private String combustivel;
}

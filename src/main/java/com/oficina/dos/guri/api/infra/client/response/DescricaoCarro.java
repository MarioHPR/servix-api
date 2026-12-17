package com.oficina.dos.guri.api.infra.client.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DescricaoCarro {
    private String placa;
    private String marca;
    private String modelo;
    private String anoModelo;
    private String anoFabricacao;
    private String cor;
}

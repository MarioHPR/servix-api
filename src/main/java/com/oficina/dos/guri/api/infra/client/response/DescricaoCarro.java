package com.oficina.dos.guri.api.infra.client.response;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DescricaoCarro {
    private String placa;
    private String marca;
    private String modelo;
    @JsonAlias("ano_modelo")
    private String anoModelo;
    @JsonAlias("ano_fabricacao")
    private String anoFabricacao;
    private String cor;
    private String combustivel;
}

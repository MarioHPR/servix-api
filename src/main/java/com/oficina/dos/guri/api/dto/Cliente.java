package com.oficina.dos.guri.api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Cliente {
    private Long id;
    private String nome;
    private String celular;
    private String cpf;
    private String cidade;
    private String rua;
    private String numero;
    private String bairro;
}

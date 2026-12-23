package com.oficina.dos.guri.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Cliente {
    private Long id;
    private String nome;
    private String celular;
    @Size(max = 14)
    private String cpfCnpj;
    @Email
    @Size(max = 100)
    private String email;
    @Size(max = 8)
    private String cep;
    private String cidade;
    private String rua;
    private String numero;
    private String bairro;
}

package com.oficina.dos.guri.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "custo_servico")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustoServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "servico")
    private String servico;

    @Column(name = "observacao")
    private String observacao;

    @Column(name = "valor")
    private BigDecimal valor;
}

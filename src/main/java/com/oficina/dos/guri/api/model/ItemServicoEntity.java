package com.oficina.dos.guri.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "item_servico")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_servico", nullable = false)
    private Long idServico;

    @Column(name = "descricao", nullable = false)
    private String descricao;

    @Column(name = "qtd", nullable = false)
    private Integer qtd;

    @Column(name = "valor_unitario", nullable = false)
    private BigDecimal valorUnitario;

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal;

}

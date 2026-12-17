package com.oficina.dos.guri.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "servico")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_status", nullable = false)
    private Long idStatus;

    @Column(name = "id_cliente", nullable = false)
    private Long idCliente;

    @Column(name = "id_veiculo", nullable = false)
    private Long idVeiculo;

    @Column(name = "tipo_servico", nullable = false)
    private String tipoServico;

    @Column(name = "valor_mao_de_obra", nullable = false)
    private Double valorMaoDeObra;

    @Column(name = "data_ordem")
    private LocalDateTime dataOrdem;

    @Column(name = "data_orcamento")
    private LocalDateTime dataOrcamento;

    @Column(name = "data_finalizado")
    private LocalDateTime dataFinalizado;

    @Column(name = "observacao")
    private String observacao;

}

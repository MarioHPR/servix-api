package com.oficina.dos.guri.api.model;

import com.oficina.dos.guri.api.model.converter.NumericBooleanConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "agenda_servicos")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AgendaServicosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_servico")
    private Long idServico;

    @Column(name = "datahora")
    private LocalDateTime dataHora;

    @Column(name = "flg_finalizado")
    @Convert(converter = NumericBooleanConverter.class)
    private Boolean flgFinalizado;

    @Column(name = "tipo_servico")
    private String tipoServico;
}

package com.oficina.dos.guri.api.repository;

import com.oficina.dos.guri.api.model.ServicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface ServicoRepository extends JpaRepository<ServicoEntity, Long> {
    List<ServicoEntity> findAllByIdCliente(Long idCliente);

    List<ServicoEntity> findAllByIdVeiculo(Long idVeiculo);

    @Query("""
            select servico from ServicoEntity servico
            where servico.tipoServico = :tipoServico
              and coalesce(servico.dataOrdem, servico.dataOrcamento) between :inicio and :fim
              and servico.idStatus in :idsStatus
            """)
    List<ServicoEntity> findAllOrdensByDataBetweenAndIdStatusIn(
            @Param("tipoServico") String tipoServico,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("idsStatus") Collection<Long> idsStatus
    );

    @Query("""
            select servico from ServicoEntity servico
            where servico.tipoServico = :tipoServico
              and coalesce(servico.dataOrdem, servico.dataOrcamento) < :data
              and servico.idStatus in :idsStatus
            """)
    List<ServicoEntity> findAllOrdensBeforeAndIdStatusIn(
            @Param("tipoServico") String tipoServico,
            @Param("data") LocalDateTime data,
            @Param("idsStatus") Collection<Long> idsStatus
    );

    List<ServicoEntity> findAllByTipoServicoAndDataOrcamentoBetweenAndIdStatus(
            String tipoServico,
            LocalDateTime inicio,
            LocalDateTime fim,
            Long idStatus
    );
}

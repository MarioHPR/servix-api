package com.oficina.dos.guri.api.repository;

import com.oficina.dos.guri.api.model.CaixaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CaixaRepository extends JpaRepository<CaixaEntity, Long>, JpaSpecificationExecutor<CaixaEntity> {

    @Query("""
            SELECT COALESCE(SUM(c.valor), 0)
            FROM CaixaEntity c
            WHERE c.idServico = :idServico
              AND c.tipoMovimentacao = 'ENTRADA'
            """)
    BigDecimal somarEntradasPorServico(@Param("idServico") Long idServico);

    @Query("""
            SELECT COALESCE(SUM(c.valor), 0)
            FROM CaixaEntity c
            WHERE c.idServico = :idServico
              AND c.tipoMovimentacao IN ('ENTRADA', 'REPASSE_FORNECEDOR')
            """)
    BigDecimal somarValoresPagosPorServico(@Param("idServico") Long idServico);

    List<CaixaEntity> findAllByIdServicoAndTipoMovimentacaoOrderByDataMovimentacaoAscIdAsc(
            Long idServico,
            String tipoMovimentacao
    );

    void deleteAllByIdServico(Long idServico);

    @Query("""
            SELECT c
            FROM CaixaEntity c
            WHERE MONTH(c.dataMovimentacao) = :mes
            ORDER BY c.dataMovimentacao DESC
            """)
    List<CaixaEntity> findByMes(@Param("mes") Integer mes);
}

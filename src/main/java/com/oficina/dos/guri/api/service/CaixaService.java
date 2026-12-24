package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.CaixaRequest;
import com.oficina.dos.guri.api.dto.response.CaixaResponse;
import com.oficina.dos.guri.api.infra.enums.SituacaoServico;
import com.oficina.dos.guri.api.infra.mappers.CaixaMapper;
import com.oficina.dos.guri.api.model.CaixaEntity;
import com.oficina.dos.guri.api.model.ServicoEntity;
import com.oficina.dos.guri.api.repository.CaixaRepository;
import com.oficina.dos.guri.api.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final CaixaMapper caixaMapper;
    private final ServicoRepository servicoRepository;
    private final ItemServicoService itemServicoService;
    private final StatusService statusService;

    @Transactional
    public void deleteCaixa(Long id) {
        CaixaEntity entity = caixaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movimentação não encontrada com ID: " + id));
        Long idServico = entity.getIdServico();
        caixaRepository.delete(entity);
        recalcularStatusPagamentoServico(idServico);
    }

    public Long inserirMovimentacaoCaixa(CaixaRequest request) {
        validarMovimentacao(request);
        CaixaEntity entity = caixaMapper.toEntity(request);
        return caixaRepository.save(entity).getId();
    }

    public BigDecimal buscarValorPagoServico(Long idServico) {
        return caixaRepository.somarValoresPagosPorServico(idServico);
    }

    public BigDecimal buscarValorMaoDeObraPago(Long idServico) {
        return caixaRepository.somarEntradasPorServico(idServico);
    }

    public void deletarMovimentacoesServico(Long idServico) {
        caixaRepository.deleteAllByIdServico(idServico);
    }

    @Transactional
    public void registrarPagamentoServico(
            Long idServico,
            String formaPagamento,
            BigDecimal valorRecebido,
            BigDecimal valorAplicado,
            BigDecimal valorMaoDeObraAplicado,
            BigDecimal valorPecasAplicado,
            BigDecimal troco,
            LocalDateTime data
    ) {
        if (idServico == null) {
            throw new IllegalArgumentException("O serviço da entrada não foi informado.");
        }
        if (valorAplicado == null || valorMaoDeObraAplicado == null || valorPecasAplicado == null
                || valorMaoDeObraAplicado.add(valorPecasAplicado).compareTo(valorAplicado) != 0) {
            throw new IllegalArgumentException("A divisão entre mão de obra e peças é inválida.");
        }
        String formaFormatada = formaPagamento.equals("DINHEIRO") ? "Dinheiro" : "PIX";
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
        String detalhesPagamento = "Pagamento OS #" + idServico
                + " | " + formaFormatada
                + " | Recebido: " + currency.format(valorRecebido)
                + " | Troco: " + currency.format(troco);
        LocalDateTime dataMovimentacao = data != null ? data : LocalDateTime.now();

        if (valorMaoDeObraAplicado.compareTo(BigDecimal.ZERO) > 0) {
            CaixaEntity entrada = new CaixaEntity();
            entrada.setIdServico(idServico);
            entrada.setDataMovimentacao(dataMovimentacao);
            entrada.setValor(valorMaoDeObraAplicado);
            entrada.setDescricao("Mão de obra OS #" + idServico + " | " + detalhesPagamento);
            entrada.setTipoMovimentacao("ENTRADA");
            caixaRepository.save(entrada);
        }
        if (valorPecasAplicado.compareTo(BigDecimal.ZERO) > 0) {
            CaixaEntity repasse = new CaixaEntity();
            repasse.setIdServico(idServico);
            repasse.setDataMovimentacao(dataMovimentacao);
            repasse.setValor(valorPecasAplicado);
            repasse.setDescricao("Repasse fornecedor OS #" + idServico + " | " + detalhesPagamento);
            repasse.setTipoMovimentacao("REPASSE_FORNECEDOR");
            caixaRepository.save(repasse);
        }
    }

    @Transactional
    public void atualizarMovimentacaoCaixa(Long id, CaixaRequest request) {
        CaixaEntity existente = caixaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movimentação não encontrada com ID: " + id));
        validarMovimentacao(request);
        CaixaEntity atualizado = caixaMapper.toEntity(request);
        atualizado.setId(existente.getId());
        atualizado.setIdServico(existente.getIdServico());
        caixaRepository.save(atualizado);
        recalcularStatusPagamentoServico(existente.getIdServico());
    }

    private void validarMovimentacao(CaixaRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados da movimentação não informados.");
        }
        if (request.getValor() == null || request.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da movimentação deve ser maior que zero.");
        }
        if (request.getTipoMovimentacao() == null
                || (!request.getTipoMovimentacao().equalsIgnoreCase("ENTRADA")
                    && !request.getTipoMovimentacao().equalsIgnoreCase("SAIDA")
                    && !request.getTipoMovimentacao().equalsIgnoreCase("REPASSE_FORNECEDOR"))) {
            throw new IllegalArgumentException(
                    "Tipo de movimentação inválido. Use ENTRADA, SAIDA ou REPASSE_FORNECEDOR."
            );
        }
        if (request.getDescricao() == null || request.getDescricao().isBlank()) {
            throw new IllegalArgumentException("A descrição da movimentação é obrigatória.");
        }
        request.setDescricao(request.getDescricao().trim());
        request.setTipoMovimentacao(request.getTipoMovimentacao().trim().toUpperCase());
        if (request.getData() == null) {
            throw new IllegalArgumentException("A data da movimentação é obrigatória.");
        }
    }

    private void recalcularStatusPagamentoServico(Long idServico) {
        if (idServico == null) return;
        ServicoEntity servico = servicoRepository.findById(idServico).orElse(null);
        if (servico == null) return;

        String statusAtual = statusService.buscarPorId(servico.getIdStatus()).getCodigo();
        if (!statusAtual.equals(SituacaoServico.PAGO.getCodigo())
                && !statusAtual.equals(SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo())
                && !statusAtual.equals(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo())) {
            return;
        }

        BigDecimal valorTotal = ServicoFinanceiro.valorTotal(
                servico,
                itemServicoService.buscarItensServico(idServico)
        );
        BigDecimal valorPago = buscarValorPagoServico(idServico);
        String statusCalculado;
        if (valorPago.compareTo(valorTotal) >= 0) {
            statusCalculado = statusAtual.equals(SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo())
                    ? SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo()
                    : SituacaoServico.PAGO.getCodigo();
        } else {
            statusCalculado = SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo();
        }

        if (!statusCalculado.equals(statusAtual)) {
            servico.setIdStatus(statusService.buscarPorCodigo(statusCalculado).getId());
            servicoRepository.save(servico);
        }
    }

    public List<CaixaResponse> buscarMovimentacoesCaixaMes(Integer mes) {
        if (mes == null || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12");
        }

        List<CaixaEntity> entities = caixaRepository.findByMes(mes);
        return caixaMapper.toDtoList(entities);
    }

    public Page<CaixaResponse> buscarMovimentacoesCaixa(
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            Integer mes,
            Integer ano,
            String tipoMovimentacao,
            Long idServico,
            BigDecimal valorMinimo,
            BigDecimal valorMaximo,
            String descricao,
            Pageable pageable
    ) {
        if (mes != null && (mes < 1 || mes > 12)) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12");
        }
        if (ano != null && ano < 1) {
            throw new IllegalArgumentException("O ano deve ser maior que zero");
        }
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final");
        }
        if (valorMinimo != null && valorMaximo != null && valorMinimo.compareTo(valorMaximo) > 0) {
            throw new IllegalArgumentException("O valor mínimo não pode ser maior que o valor máximo");
        }

        String descricaoFiltro = descricao == null || descricao.isBlank() ? null : descricao.trim();
        String tipoFiltro = tipoMovimentacao == null || tipoMovimentacao.isBlank()
                ? null
                : tipoMovimentacao.trim();

        Specification<CaixaEntity> filtro = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (dataInicio != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("dataMovimentacao"), dataInicio));
            }
            if (dataFim != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("dataMovimentacao"), dataFim));
            }
            if (mes != null) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.function(
                                "date_part",
                                Double.class,
                                criteriaBuilder.literal("month"),
                                root.get("dataMovimentacao")),
                        mes.doubleValue()));
            }
            if (ano != null) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.function(
                                "date_part",
                                Double.class,
                                criteriaBuilder.literal("year"),
                                root.get("dataMovimentacao")),
                        ano.doubleValue()));
            }
            if (tipoFiltro != null) {
                predicates.add(criteriaBuilder.equal(root.get("tipoMovimentacao"), tipoFiltro));
            }
            if (idServico != null) {
                predicates.add(criteriaBuilder.equal(root.get("idServico"), idServico));
            }
            if (valorMinimo != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("valor"), valorMinimo));
            }
            if (valorMaximo != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("valor"), valorMaximo));
            }
            if (descricaoFiltro != null) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("descricao")),
                        "%" + descricaoFiltro.toLowerCase(Locale.ROOT) + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return caixaRepository.findAll(filtro, pageable).map(caixaMapper::toDto);
    }
}

package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.model.CaixaEntity;
import com.oficina.dos.guri.api.model.ServicoEntity;
import com.oficina.dos.guri.api.repository.CaixaRepository;
import com.oficina.dos.guri.api.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CaixaRepasseHistoricoMigration implements ApplicationRunner {
    private static final String TYPE_CONSTRAINT_VERSION = "2026-12-cash-movement-type-check";
    private static final String VERSION = "2026-12-split-service-payments";
    private static final String HISTORY_TABLE = "servix_migration_history";

    private final JdbcTemplate jdbcTemplate;
    private final PlatformTransactionManager transactionManager;
    private final CaixaRepository caixaRepository;
    private final ServicoRepository servicoRepository;
    private final ItemServicoService itemServicoService;

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS servix_migration_history (
                    version VARCHAR(100) PRIMARY KEY,
                    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            int constraintClaimed = jdbcTemplate.update(
                    "INSERT INTO " + HISTORY_TABLE + " (version) VALUES (?) ON CONFLICT (version) DO NOTHING",
                    TYPE_CONSTRAINT_VERSION
            );
            if (constraintClaimed > 0) {
                jdbcTemplate.execute("ALTER TABLE caixa DROP CONSTRAINT IF EXISTS ck_caixa_tipo");
                jdbcTemplate.execute("""
                        ALTER TABLE caixa
                        ADD CONSTRAINT ck_caixa_tipo
                        CHECK (tipo_movimentacao IN ('ENTRADA', 'SAIDA', 'REPASSE_FORNECEDOR'))
                        """);
            }

            int claimed = jdbcTemplate.update(
                    "INSERT INTO " + HISTORY_TABLE + " (version) VALUES (?) ON CONFLICT (version) DO NOTHING",
                    VERSION
            );
            if (claimed == 0) return;
            migrateExistingPayments();
        });
    }

    private void migrateExistingPayments() {
        for (ServicoEntity servico : servicoRepository.findAll()) {
            List<CaixaEntity> pagamentos = caixaRepository
                    .findAllByIdServicoAndTipoMovimentacaoOrderByDataMovimentacaoAscIdAsc(
                            servico.getId(),
                            "ENTRADA"
                    )
                    .stream()
                    .filter(payment -> payment.getDescricao() != null
                            && payment.getDescricao().startsWith("Pagamento OS #"))
                    .toList();
            if (pagamentos.isEmpty()) continue;

            BigDecimal pecas = ServicoFinanceiro.valorPecas(
                    itemServicoService.buscarItensServico(servico.getId())
            );
            if (pecas.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal saldoMaoDeObra = ServicoFinanceiro.valorMaoDeObra(servico);
            for (CaixaEntity pagamento : pagamentos) {
                String descricaoOriginal = pagamento.getDescricao();
                BigDecimal valorOriginal = pagamento.getValor();
                ServicoFinanceiro.PagamentoDistribuido distribuicao =
                        ServicoFinanceiro.distribuirPagamento(valorOriginal, saldoMaoDeObra);
                saldoMaoDeObra = saldoMaoDeObra.subtract(distribuicao.maoDeObra());

                if (distribuicao.maoDeObra().compareTo(BigDecimal.ZERO) > 0) {
                    pagamento.setValor(distribuicao.maoDeObra());
                    pagamento.setDescricao("Mão de obra OS #" + servico.getId()
                            + " | " + descricaoOriginal);
                    caixaRepository.save(pagamento);
                }

                if (distribuicao.pecas().compareTo(BigDecimal.ZERO) > 0) {
                    if (distribuicao.maoDeObra().compareTo(BigDecimal.ZERO) == 0) {
                        pagamento.setTipoMovimentacao("REPASSE_FORNECEDOR");
                        pagamento.setDescricao("Repasse fornecedor OS #" + servico.getId()
                                + " | " + descricaoOriginal);
                        caixaRepository.save(pagamento);
                    } else {
                        CaixaEntity repasse = new CaixaEntity();
                        repasse.setIdServico(servico.getId());
                        repasse.setDataMovimentacao(pagamento.getDataMovimentacao());
                        repasse.setValor(distribuicao.pecas());
                        repasse.setDescricao("Repasse fornecedor OS #" + servico.getId()
                                + " | " + descricaoOriginal);
                        repasse.setTipoMovimentacao("REPASSE_FORNECEDOR");
                        caixaRepository.save(repasse);
                    }
                }
            }
        }
    }
}

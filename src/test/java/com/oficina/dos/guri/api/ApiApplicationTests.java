package com.oficina.dos.guri.api;

import com.oficina.dos.guri.api.dto.response.CaixaResponse;
import com.oficina.dos.guri.api.infra.enums.SituacaoServico;
import com.oficina.dos.guri.api.model.CaixaEntity;
import com.oficina.dos.guri.api.repository.CaixaRepository;
import com.oficina.dos.guri.api.repository.StatusRepository;
import com.oficina.dos.guri.api.service.CaixaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ApiApplicationTests {

	@Autowired
	private CaixaRepository caixaRepository;

	@Autowired
	private CaixaService caixaService;

	@Autowired
	private StatusRepository statusRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void initializesStatusAwaitingPayment() {
		assertTrue(statusRepository.findByCodigo(
				SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo()).isPresent());
	}

	@Test
	void initializesStatusPaidNotDelivered() {
		assertTrue(statusRepository.findByCodigo(
				SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo()).isPresent());
	}

	@Test
	void calculatesPaidServiceValueFromCashEntries() {
		assertNotNull(caixaRepository.somarEntradasPorServico(-1L));
	}

	@Test
	@Transactional
	void searchesCaixaByMonthAndYearWhenOtherFiltersAreOmitted() {
		CaixaEntity movimentacao = new CaixaEntity();
		movimentacao.setDataMovimentacao(LocalDateTime.of(2026, 12, 14, 12, 0));
		movimentacao.setValor(BigDecimal.ONE);
		movimentacao.setDescricao("Teste de filtro");
		movimentacao.setTipoMovimentacao("ENTRADA");
		caixaRepository.save(movimentacao);

		Page<CaixaResponse> result = caixaService.buscarMovimentacoesCaixa(
				null,
				null,
				12,
				2026,
				null,
				null,
				null,
				null,
				null,
				PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "dataMovimentacao")));

		assertTrue(result.getContent().stream()
				.anyMatch(item -> item.getId() != null && "Teste de filtro".equals(item.getDescricao())));
	}
}

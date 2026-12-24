package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.PagamentoServicoRequest;
import com.oficina.dos.guri.api.dto.response.ItensServicoResponse;
import com.oficina.dos.guri.api.dto.response.PagamentoServicoResponse;
import com.oficina.dos.guri.api.infra.enums.SituacaoServico;
import com.oficina.dos.guri.api.infra.mappers.ServicoMapper;
import com.oficina.dos.guri.api.model.ServicoEntity;
import com.oficina.dos.guri.api.model.StatusEntity;
import com.oficina.dos.guri.api.repository.CustoServicoRepository;
import com.oficina.dos.guri.api.repository.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicoServicePaymentTest {

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private ServicoMapper servicoMapper;

    @Mock
    private StatusService statusService;

    @Mock
    private ItemServicoService itemServicoService;

    @Mock
    private ClienteService clienteService;

    @Mock
    private VeiculoService veiculoService;

    @Mock
    private AgendaServicoService agendaServicoService;

    @Mock
    private CustoServicoRepository custoServicoRepository;

    @Mock
    private CaixaService caixaService;

    @InjectMocks
    private ServicoService service;

    @Test
    void partialPaymentKeepsServiceAwaitingPayment() {
        ServicoEntity servico = servico();
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of());
        when(caixaService.buscarValorPagoServico(1L)).thenReturn(BigDecimal.ZERO);
        when(caixaService.buscarValorMaoDeObraPago(1L)).thenReturn(BigDecimal.ZERO);
        when(statusService.buscarPorCodigo(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo()))
                .thenReturn(status(2L, SituacaoServico.AGUARDANDO_PAGAMENTO));

        PagamentoServicoResponse result = service.atualizarStatusServico(1L, "PAGO", pagamento("PIX", "40.00"));

        assertEquals(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo(), result.getStatusCodigo());
        assertEquals(new BigDecimal("40.00"), result.getValorAplicado());
        assertEquals(new BigDecimal("0.00"), result.getTroco());
        assertEquals(new BigDecimal("60.00"), result.getSaldoDevedor());
        assertEquals(2L, servico.getIdStatus());
        verify(caixaService).registrarPagamentoServico(
                eq(1L),
                eq("PIX"),
                eq(new BigDecimal("40.00")),
                eq(new BigDecimal("40.00")),
                eq(new BigDecimal("40.00")),
                eq(new BigDecimal("0.00")),
                eq(new BigDecimal("0.00")),
                any()
        );
    }

    @Test
    void overpaymentClearsRemainingBalanceAndRecordsChange() {
        ServicoEntity servico = servico();
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of());
        when(caixaService.buscarValorPagoServico(1L)).thenReturn(new BigDecimal("40.00"));
        when(caixaService.buscarValorMaoDeObraPago(1L)).thenReturn(new BigDecimal("40.00"));
        when(statusService.buscarPorCodigo(SituacaoServico.PAGO.getCodigo()))
                .thenReturn(status(3L, SituacaoServico.PAGO));

        PagamentoServicoResponse result = service.atualizarStatusServico(1L, "PAGO", pagamento("DINHEIRO", "70.00"));

        assertEquals(SituacaoServico.PAGO.getCodigo(), result.getStatusCodigo());
        assertEquals(new BigDecimal("60.00"), result.getValorAplicado());
        assertEquals(new BigDecimal("10.00"), result.getTroco());
        assertEquals(new BigDecimal("0.00"), result.getSaldoDevedor());
        assertEquals(3L, servico.getIdStatus());
        verify(caixaService).registrarPagamentoServico(
                eq(1L),
                eq("DINHEIRO"),
                eq(new BigDecimal("70.00")),
                eq(new BigDecimal("60.00")),
                eq(new BigDecimal("60.00")),
                eq(new BigDecimal("0.00")),
                eq(new BigDecimal("10.00")),
                any()
        );
    }

    @Test
    void fullPaymentCanLeaveServicePaidAndNotDelivered() {
        ServicoEntity servico = servico();
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of());
        when(caixaService.buscarValorPagoServico(1L)).thenReturn(BigDecimal.ZERO);
        when(caixaService.buscarValorMaoDeObraPago(1L)).thenReturn(BigDecimal.ZERO);
        when(statusService.buscarPorCodigo(SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo()))
                .thenReturn(status(4L, SituacaoServico.PAGO_NAO_ENTREGUE));

        PagamentoServicoResponse result = service.atualizarStatusServico(
                1L, "PAGO_NAO_ENTREGUE", pagamento("PIX", "100.00"));

        assertEquals(SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo(), result.getStatusCodigo());
        assertEquals(4L, servico.getIdStatus());
    }

    @Test
    void partialPaymentRecordsLaborFirstAndPassesRemainingPartsToSupplier() {
        ServicoEntity servico = servico();
        ItensServicoResponse item = new ItensServicoResponse();
        item.setDescricao("Filtro");
        item.setValorTotal(new BigDecimal("80.00"));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of(item));
        when(caixaService.buscarValorPagoServico(1L)).thenReturn(BigDecimal.ZERO);
        when(caixaService.buscarValorMaoDeObraPago(1L)).thenReturn(BigDecimal.ZERO);
        when(statusService.buscarPorCodigo(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo()))
                .thenReturn(status(2L, SituacaoServico.AGUARDANDO_PAGAMENTO));

        PagamentoServicoResponse result = service.atualizarStatusServico(
                1L, "PAGO", pagamento("PIX", "130.00"));

        assertEquals(new BigDecimal("50.00"), result.getSaldoDevedor());
        verify(caixaService).registrarPagamentoServico(
                eq(1L),
                eq("PIX"),
                eq(new BigDecimal("130.00")),
                eq(new BigDecimal("130.00")),
                eq(new BigDecimal("100.00")),
                eq(new BigDecimal("30.00")),
                eq(new BigDecimal("0.00")),
                any()
        );
    }

    @Test
    void deletingOrderAlsoDeletesItsPaymentsScheduleAndItemsRegardlessOfStatus() {
        ServicoEntity servico = servico();
        servico.setTipoServico("ORDEM");
        servico.setIdStatus(3L);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));

        service.deletarServico(1L);

        verify(caixaService).deletarMovimentacoesServico(1L);
        verify(agendaServicoService).deletarAgendaServicoPorServico(1L);
        verify(itemServicoService).deletarItensServico(1L);
        verify(servicoRepository).delete(servico);
    }

    @Test
    void earlyCompletionMovesOrderDateToCompletionDate() {
        ServicoEntity servico = servico();
        servico.setDataOrdem(LocalDateTime.now().plusDays(1));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of());
        when(caixaService.buscarValorPagoServico(1L)).thenReturn(BigDecimal.ZERO);
        when(caixaService.buscarValorMaoDeObraPago(1L)).thenReturn(BigDecimal.ZERO);
        when(statusService.buscarPorCodigo(SituacaoServico.PAGO.getCodigo()))
                .thenReturn(status(3L, SituacaoServico.PAGO));

        service.atualizarStatusServico(1L, "PAGO", pagamento("PIX", "100.00"));

        assertEquals(servico.getDataFinalizado(), servico.getDataOrdem());
    }

    private ServicoEntity servico() {
        ServicoEntity servico = new ServicoEntity();
        servico.setId(1L);
        servico.setIdStatus(1L);
        servico.setValorMaoDeObra(100.0);
        return servico;
    }

    private StatusEntity status(Long id, SituacaoServico situacao) {
        return new StatusEntity(id, situacao.getCodigo(), situacao.getDescricao());
    }

    private PagamentoServicoRequest pagamento(String formaPagamento, String valorRecebido) {
        PagamentoServicoRequest pagamento = new PagamentoServicoRequest();
        pagamento.setFormaPagamento(formaPagamento);
        pagamento.setValorRecebido(new BigDecimal(valorRecebido));
        return pagamento;
    }
}

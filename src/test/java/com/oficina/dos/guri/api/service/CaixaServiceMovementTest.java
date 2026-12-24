package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.StatusDTO;
import com.oficina.dos.guri.api.dto.request.CaixaRequest;
import com.oficina.dos.guri.api.infra.enums.SituacaoServico;
import com.oficina.dos.guri.api.infra.mappers.CaixaMapper;
import com.oficina.dos.guri.api.model.CaixaEntity;
import com.oficina.dos.guri.api.model.ServicoEntity;
import com.oficina.dos.guri.api.model.StatusEntity;
import com.oficina.dos.guri.api.repository.CaixaRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CaixaServiceMovementTest {

    @Mock
    private CaixaRepository caixaRepository;

    @Mock
    private CaixaMapper caixaMapper;

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private ItemServicoService itemServicoService;

    @Mock
    private StatusService statusService;

    @InjectMocks
    private CaixaService service;

    @Test
    void deletingLinkedPaymentRecalculatesServiceAsAwaitingPayment() {
        CaixaEntity payment = new CaixaEntity();
        payment.setId(10L);
        payment.setIdServico(1L);
        payment.setValor(new BigDecimal("100.00"));
        payment.setTipoMovimentacao("ENTRADA");

        ServicoEntity servico = new ServicoEntity();
        servico.setId(1L);
        servico.setIdStatus(3L);
        servico.setValorMaoDeObra(100.0);

        StatusDTO currentStatus = new StatusDTO();
        currentStatus.setCodigo(SituacaoServico.PAGO.getCodigo());
        when(caixaRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(statusService.buscarPorId(3L)).thenReturn(currentStatus);
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of());
        when(caixaRepository.somarValoresPagosPorServico(1L)).thenReturn(BigDecimal.ZERO);
        when(statusService.buscarPorCodigo(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo()))
                .thenReturn(new StatusEntity(
                        2L,
                        SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo(),
                        SituacaoServico.AGUARDANDO_PAGAMENTO.getDescricao()
                ));

        service.deleteCaixa(10L);

        assertEquals(2L, servico.getIdStatus());
        verify(caixaRepository).delete(payment);
        verify(servicoRepository).save(servico);
    }

    @Test
    void updatingLinkedMovementKeepsItsServiceAssociation() {
        CaixaEntity existing = new CaixaEntity();
        existing.setId(10L);
        existing.setIdServico(1L);
        existing.setTipoMovimentacao("ENTRADA");

        CaixaEntity updated = new CaixaEntity();
        CaixaRequest request = new CaixaRequest();
        request.setValor(new BigDecimal("100.00"));
        request.setDescricao("Pagamento ajustado");
        request.setData(LocalDateTime.of(2026, 12, 23, 12, 0));
        request.setTipoMovimentacao("ENTRADA");

        ServicoEntity servico = new ServicoEntity();
        servico.setId(1L);
        servico.setIdStatus(3L);
        servico.setValorMaoDeObra(100.0);

        StatusDTO currentStatus = new StatusDTO();
        currentStatus.setCodigo(SituacaoServico.PAGO.getCodigo());
        when(caixaRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(caixaMapper.toEntity(request)).thenReturn(updated);
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(statusService.buscarPorId(3L)).thenReturn(currentStatus);
        when(itemServicoService.buscarItensServico(1L)).thenReturn(List.of());
        when(caixaRepository.somarValoresPagosPorServico(1L)).thenReturn(new BigDecimal("100.00"));

        service.atualizarMovimentacaoCaixa(10L, request);

        assertEquals(1L, updated.getIdServico());
        verify(caixaRepository).save(updated);
    }
}

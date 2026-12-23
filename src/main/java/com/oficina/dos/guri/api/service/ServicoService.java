package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.request.AgendaServicoRequest;
import com.oficina.dos.guri.api.dto.request.ItemServicoRequest;
import com.oficina.dos.guri.api.dto.request.PagamentoServicoRequest;
import com.oficina.dos.guri.api.dto.request.ServicoRequest;
import com.oficina.dos.guri.api.dto.response.AgendaItemResponse;
import com.oficina.dos.guri.api.dto.response.CustoServicoResponse;
import com.oficina.dos.guri.api.dto.response.ItensServicoResponse;
import com.oficina.dos.guri.api.dto.response.PagamentoServicoResponse;
import com.oficina.dos.guri.api.dto.response.SaldoPagamentoResponse;
import com.oficina.dos.guri.api.dto.response.ServicoResponse;
import com.oficina.dos.guri.api.infra.enums.SituacaoServico;
import com.oficina.dos.guri.api.infra.mappers.ServicoMapper;
import com.oficina.dos.guri.api.model.CustoServicoEntity;
import com.oficina.dos.guri.api.model.ServicoEntity;
import com.oficina.dos.guri.api.model.StatusEntity;
import com.oficina.dos.guri.api.repository.CustoServicoRepository;
import com.oficina.dos.guri.api.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServicoService {
    private static final String LABOR_ITEM_PREFIX = " [[MO:";
    private static final String LABOR_OBSERVATION_SEPARATOR = " — ";
    private static final Pattern LABOR_ITEM_SUFFIX = Pattern.compile(" \\[\\[MO:(\\d+)]]$");

    private final ServicoRepository servicoRepository;
    private final ServicoMapper servicoMapper;
    private final StatusService statusService;
    private final ItemServicoService itemServicoService;
    private final ClienteService clienteService;
    private final VeiculoService veiculoService;
    private final AgendaServicoService agendaServicoService;
    private final CustoServicoRepository custoServicoRepository;
    private final CaixaService caixaService;

    public List<ServicoResponse> getTodosServicosCliente(Long idCliente) {
        List<ServicoEntity> servicoEntities = servicoRepository.findAllByIdCliente(idCliente);
        return servicoEntities.stream().map(this::toResponse).toList();
    }

    public List<ServicoResponse> getTodosServicosPorVeiculo(Long idVeiculo) {
        List<ServicoEntity> servicoEntities = servicoRepository.findAllByIdVeiculo(idVeiculo);
        return servicoEntities.stream().map(this::toResponse).toList();
    }

    public List<AgendaItemResponse> getAgenda(LocalDate data) {
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        LocalDate inicioMes = data.withDayOfMonth(1);
        LocalDate fimMes = data.withDayOfMonth(data.lengthOfMonth());
        LocalDateTime inicio = inicioMes.atStartOfDay();
        LocalDateTime fim = fimMes.atTime(LocalTime.MAX);
        Long statusOrcamentoAberto = statusService.buscarPorCodigo(SituacaoServico.ABERTO.getCodigo()).getId();
        List<Long> statusAbertos = List.of(
                statusOrcamentoAberto,
                statusService.buscarPorCodigo(SituacaoServico.EM_ANDAMENTO.getCodigo()).getId(),
                statusService.buscarPorCodigo(SituacaoServico.AGUARD_PECAS.getCodigo()).getId()
        );
        List<AgendaItemResponse> agenda = new ArrayList<>();

        LocalDateTime inicioHoje = hoje.atStartOfDay();
        if (data.getYear() == hoje.getYear() && data.getMonth() == hoje.getMonth()) {
            servicoRepository.findAllOrdensBeforeAndIdStatusIn(
                            "ORDEM", inicioHoje, statusAbertos
                    )
                    .forEach(servico -> agenda.add(toAgendaItem(servico, hoje)));
        }
        if (!fimMes.isBefore(hoje)) {
            LocalDateTime inicioAgenda = inicioMes.isBefore(hoje) ? inicioHoje : inicio;
            servicoRepository.findAllOrdensByDataBetweenAndIdStatusIn(
                            "ORDEM", inicioAgenda, fim, statusAbertos
                    )
                    .forEach(servico -> agenda.add(toAgendaItem(servico, dataOrdem(servico).toLocalDate())));
            servicoRepository.findAllByTipoServicoAndDataOrcamentoBetweenAndIdStatus(
                            "ORCAMENTO", inicioAgenda, fim, statusOrcamentoAberto
                    )
                    .forEach(servico -> agenda.add(toAgendaItem(servico, servico.getDataOrcamento().toLocalDate())));
        }

        return agenda.stream()
                .sorted((first, second) -> first.getData().compareTo(second.getData()))
                .toList();
    }

    public ServicoResponse getServicoPorId(Long idServico) {
        ServicoEntity servicoEntity = servicoRepository.findById(idServico)
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado com ID: " + idServico));
        return toResponse(servicoEntity);
    }

    @Transactional
    public Long criarServico(ServicoRequest request) {
        List<CustoServicoEntity> custosMaoDeObra = request.getCustosMaoDeObraIds() == null
                ? List.of()
                : buscarCustosMaoDeObra(request.getCustosMaoDeObraIds());
        if (request.getCustosMaoDeObraIds() != null) {
            request.setValorMaoDeObra(somarValores(custosMaoDeObra));
        }
        ServicoEntity servicoEntity = servicoMapper.toEntity(request);
        ajustarSituacaoServico(SituacaoServico.ABERTO.getCodigo(), servicoEntity);
        ServicoEntity savedServico = servicoRepository.saveAndFlush(servicoEntity);
        List<ItemServicoRequest> itensServico = incluirMaoDeObra(request.getItensServico(), custosMaoDeObra);
        if (!itensServico.isEmpty()) {
            itemServicoService.salvarTodosItens(savedServico.getId(), itensServico);
        }
        criarAgendaServico(savedServico);
        return savedServico.getId();
    }

    private void criarAgendaServico(ServicoEntity savedServico) {
        AgendaServicoRequest agendaRequest = new AgendaServicoRequest();
        agendaRequest.setIdServico(savedServico.getId());
        LocalDateTime dataHora = savedServico.getDataOrdem() != null ? savedServico.getDataOrdem() : savedServico.getDataOrcamento();
        agendaRequest.setDataHora(dataHora);
        agendaRequest.setTipoServico(savedServico.getTipoServico());
        agendaServicoService.criarNovaAgendaServico(agendaRequest);
    }

    @Transactional
    public void atualizarServico(Long idServico, ServicoRequest request) {
        ServicoEntity servicoEntity = servicoRepository.findById(idServico)
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado com ID: " + idServico));
        List<ItensServicoResponse> itensExistentes = itemServicoService.buscarItensServico(idServico);
        List<ItensServicoResponse> maoDeObraExistente = itensExistentes.stream()
                .filter(item -> extrairIdMaoDeObra(item.getDescricao()) != null)
                .toList();
        List<CustoServicoEntity> custosSelecionados = request.getCustosMaoDeObraIds() == null
                ? List.of()
                : buscarCustosMaoDeObra(request.getCustosMaoDeObraIds());
        if (request.getCustosMaoDeObraIds() != null) {
            BigDecimal valorAtual = servicoEntity.getValorMaoDeObra() == null
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(servicoEntity.getValorMaoDeObra());
            BigDecimal valorMaoDeObraSalvo = maoDeObraExistente.stream()
                    .map(ItensServicoResponse::getValorUnidade)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal valorLegado = valorAtual.subtract(valorMaoDeObraSalvo);
            request.setValorMaoDeObra(valorLegado.add(somarValores(custosSelecionados)));
        }
        ServicoEntity atualizado = servicoMapper.toEntity(request);
        atualizado.setId(servicoEntity.getId());
        atualizado.setIdStatus(servicoEntity.getIdStatus());
        servicoRepository.save(atualizado);
        if (request.getCustosMaoDeObraIds() == null) {
            if (request.getItensServico() != null) {
                request.setItensServico(preservarMaoDeObraExistente(
                        request.getItensServico(),
                        maoDeObraExistente
                ));
            }
        } else {
            request.setItensServico(incluirMaoDeObra(request.getItensServico(), custosSelecionados));
        }
        if (request.getItensServico() != null) {
            itemServicoService.substituirTodosItens(idServico, request.getItensServico());
        }
        atualizarAgendaServico(idServico, request);
    }

    private void atualizarAgendaServico(Long idServico, ServicoRequest request) {
        LocalDateTime dataAjustada = request.getDataOrcamento();
        if(request.getTipoServico().equals("ORDEM") && request.getDataOrdem() != null) {
            dataAjustada = request.getDataOrdem();
        }
        AgendaServicoRequest agendaRequest = new AgendaServicoRequest();
        agendaRequest.setIdServico(idServico);
        agendaRequest.setDataHora(dataAjustada);
        agendaRequest.setTipoServico(request.getTipoServico());
        agendaServicoService.atualizarAgendaServico(idServico, agendaRequest);
    }

    @Transactional
    public PagamentoServicoResponse atualizarStatusServico(
            Long idServico,
            String codigoStatus,
            PagamentoServicoRequest pagamento
    ) {
        ServicoEntity servicoEntity = servicoRepository.findById(idServico)
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado com ID: " + idServico));
        LocalDateTime dataPagamento = LocalDateTime.now();
        String codigoNormalizado = switch (codigoStatus) {
            case "FINALIZADO" -> SituacaoServico.PAGO.getCodigo();
            case "FINALIZADO_N_PAGO" -> SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo();
            default -> codigoStatus;
        };
        boolean pagoSemEntrega = SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo().equals(codigoNormalizado);

        PagamentoServicoResponse resultadoPagamento = null;
        if (SituacaoServico.PAGO.getCodigo().equals(codigoNormalizado) || pagoSemEntrega) {
            if (pagamento == null || pagamento.getValorRecebido() == null) {
                throw new IllegalArgumentException("Informe um valor recebido maior que zero.");
            }
            BigDecimal valorRecebido;
            try {
                valorRecebido = pagamento.getValorRecebido().setScale(2, java.math.RoundingMode.UNNECESSARY);
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException("O valor recebido deve ter no máximo duas casas decimais.", exception);
            }
            if (valorRecebido.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Informe um valor recebido maior que zero.");
            }
            if (pagamento.getFormaPagamento() == null) {
                throw new IllegalArgumentException("A forma de pagamento deve ser PIX ou DINHEIRO.");
            }
            String formaPagamento = pagamento.getFormaPagamento().trim().toUpperCase(Locale.ROOT);
            if (!formaPagamento.equals("PIX") && !formaPagamento.equals("DINHEIRO")) {
                throw new IllegalArgumentException("A forma de pagamento deve ser PIX ou DINHEIRO.");
            }

            BigDecimal valorTotal = calcularValorTotalServico(idServico, servicoEntity);
            BigDecimal valorPago = caixaService.buscarValorPagoServico(idServico);
            BigDecimal saldoDevedor = valorTotal.subtract(valorPago).max(BigDecimal.ZERO);
            if (saldoDevedor.compareTo(BigDecimal.ZERO) == 0) {
                throw new IllegalArgumentException("Esta ordem de serviço não possui saldo devedor.");
            }

            BigDecimal valorAplicado = valorRecebido.min(saldoDevedor);
            BigDecimal troco = valorRecebido.subtract(valorAplicado);
            saldoDevedor = saldoDevedor.subtract(valorAplicado);
            String statusPago = pagoSemEntrega
                    ? SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo()
                    : SituacaoServico.PAGO.getCodigo();
            codigoNormalizado = saldoDevedor.compareTo(BigDecimal.ZERO) == 0
                    ? statusPago
                    : SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo();

            caixaService.registrarPagamentoServico(
                    idServico,
                    formaPagamento,
                    valorRecebido,
                    valorAplicado,
                    troco,
                    dataPagamento
            );
            resultadoPagamento = new PagamentoServicoResponse(
                    codigoNormalizado,
                    formaPagamento,
                    valorRecebido,
                    valorAplicado,
                    troco,
                    saldoDevedor
            );
        } else if (pagamento != null) {
            throw new IllegalArgumentException("Dados de pagamento só podem ser enviados ao finalizar como pago.");
        }

        ajustarSituacaoServico(codigoNormalizado, servicoEntity);
        if (codigoNormalizado.equals(SituacaoServico.PAGO.getCodigo())
                || codigoNormalizado.equals(SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo())
                || codigoNormalizado.equals(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo())) {
            agendaServicoService.atualizarStatusAgendaServico(idServico, true);
        }
        if(codigoNormalizado.equals(SituacaoServico.EM_ANDAMENTO.getCodigo())) {
            if ("ORCAMENTO".equals(servicoEntity.getTipoServico()) && servicoEntity.getDataOrdem() == null) {
                servicoEntity.setDataOrdem(servicoEntity.getDataOrcamento());
            }
            servicoEntity.setTipoServico("ORDEM");
        }
        if (codigoNormalizado.equals(SituacaoServico.PAGO.getCodigo())
                || codigoNormalizado.equals(SituacaoServico.PAGO_NAO_ENTREGUE.getCodigo())
                || codigoNormalizado.equals(SituacaoServico.AGUARDANDO_PAGAMENTO.getCodigo())) {
            LocalDateTime dataFinalizado = servicoEntity.getDataFinalizado() == null
                    ? dataPagamento
                    : servicoEntity.getDataFinalizado();
            if (servicoEntity.getDataOrdem() != null
                    && servicoEntity.getDataOrdem().isAfter(dataFinalizado)) {
                servicoEntity.setDataOrdem(dataFinalizado);
            }
            servicoEntity.setDataFinalizado(dataFinalizado);
        }
        servicoRepository.save(servicoEntity);
        return resultadoPagamento;
    }

    public SaldoPagamentoResponse buscarSaldoPagamento(Long idServico) {
        ServicoEntity servicoEntity = servicoRepository.findById(idServico)
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado com ID: " + idServico));
        BigDecimal valorTotal = calcularValorTotalServico(idServico, servicoEntity);
        BigDecimal valorPago = caixaService.buscarValorPagoServico(idServico);
        BigDecimal saldoDevedor = valorTotal.subtract(valorPago).max(BigDecimal.ZERO);
        return new SaldoPagamentoResponse(valorTotal, valorPago, saldoDevedor);
    }

    @Transactional
    public void deletarServico(Long idServico) {
        ServicoEntity servicoEntity = servicoRepository.findById(idServico)
                .orElseThrow(() -> new RuntimeException("Serviço não encontrado com ID: " + idServico));
        boolean ordem = "ORDEM".equals(servicoEntity.getTipoServico());
        boolean orcamentoAberto = "ORCAMENTO".equals(servicoEntity.getTipoServico())
                && servicoEntity.getIdStatus().equals(
                        statusService.buscarPorCodigo(SituacaoServico.ABERTO.getCodigo()).getId());
        if (!ordem && !orcamentoAberto) {
            throw new RuntimeException("Somente ordens de serviço ou orçamentos em aberto podem ser excluídos.");
        }

        caixaService.deletarMovimentacoesServico(idServico);
        agendaServicoService.deletarAgendaServicoPorServico(idServico);
        itemServicoService.deletarItensServico(idServico);
        servicoRepository.delete(servicoEntity);
    }

    private void ajustarSituacaoServico(String codigoStatus, ServicoEntity servicoEntity) {
        StatusEntity status = statusService.buscarPorCodigo(codigoStatus);
        servicoEntity.setIdStatus(status.getId());
    }

    private BigDecimal calcularValorTotalServico(Long idServico, ServicoEntity servicoEntity) {
        BigDecimal valorMaoDeObra = servicoEntity.getValorMaoDeObra() == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(servicoEntity.getValorMaoDeObra());
        BigDecimal valorItens = itemServicoService.buscarItensServico(idServico).stream()
                .filter(item -> extrairIdMaoDeObra(item.getDescricao()) == null)
                .map(ItensServicoResponse::getValorTotal)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return valorMaoDeObra.add(valorItens);
    }

    private ServicoResponse toResponse(ServicoEntity entity) {
        ServicoResponse response = servicoMapper.toDto(entity);
        response.setCliente(clienteService.buscarClientePorId(entity.getIdCliente()));
        response.setVeiculo(veiculoService.buscarVeiculoPorId(entity.getIdVeiculo()));
        response.setStatus(statusService.buscarPorId(entity.getIdStatus()));
        List<ItensServicoResponse> itensServico = itemServicoService.buscarItensServico(entity.getId());
        response.setItensServico(itensServico.stream()
                .filter(item -> extrairIdMaoDeObra(item.getDescricao()) == null)
                .toList());
        response.setCustosMaoDeObra(itensServico.stream()
                .filter(item -> extrairIdMaoDeObra(item.getDescricao()) != null)
                .map(this::converterParaCustoServico)
                .toList());
        return response;
    }

    private AgendaItemResponse toAgendaItem(ServicoEntity entity, LocalDate dataExibicao) {
        ServicoResponse servico = toResponse(entity);
        AgendaItemResponse item = new AgendaItemResponse();
        item.setIdServico(servico.getIdServico());
        item.setTipoServico(servico.getTipoServico());
        LocalDateTime dataOriginal = "ORDEM".equals(servico.getTipoServico())
                ? dataOrdem(entity)
                : servico.getDataOrcamento();
        item.setData(LocalDateTime.of(dataExibicao, dataOriginal.toLocalTime()));
        item.setClienteNome(servico.getCliente() == null ? null : servico.getCliente().getNome());
        item.setVeiculoDescricao(servico.getVeiculo() == null
                ? null
                : String.join(" ", List.of(
                        servico.getVeiculo().getMarca() == null ? "" : servico.getVeiculo().getMarca(),
                        servico.getVeiculo().getModelo() == null ? "" : servico.getVeiculo().getModelo()
                )).trim() + (servico.getVeiculo().getPlaca() == null
                        ? ""
                        : " · " + servico.getVeiculo().getPlaca()));
        item.setStatusCodigo(servico.getStatus() == null ? null : servico.getStatus().getCodigo());
        item.setStatusDescricao(servico.getStatus() == null ? null : servico.getStatus().getDescricao());
        item.setDescricao(servico.getItensServico() == null
                ? null
                : servico.getItensServico().stream()
                        .map(ItensServicoResponse::getDescricao)
                        .filter(descricao -> descricao != null && !descricao.isBlank())
                        .findFirst()
                        .orElse(null));
        return item;
    }

    private LocalDateTime dataOrdem(ServicoEntity servico) {
        return servico.getDataOrdem() != null ? servico.getDataOrdem() : servico.getDataOrcamento();
    }

    private List<CustoServicoEntity> buscarCustosMaoDeObra(List<Long> ids) {
        List<CustoServicoEntity> custos = custoServicoRepository.findAllById(ids);
        Map<Long, CustoServicoEntity> custosPorId = custos.stream()
                .collect(Collectors.toMap(CustoServicoEntity::getId, Function.identity()));
        if (custosPorId.size() != new HashSet<>(ids).size()) {
            throw new IllegalArgumentException("Um ou mais custos de mão de obra não foram encontrados.");
        }
        return ids.stream().map(id -> {
            CustoServicoEntity custo = custosPorId.get(id);
            if (custo.getValor() == null) {
                throw new IllegalArgumentException("A mão de obra selecionada não possui valor cadastrado.");
            }
            return custo;
        }).toList();
    }

    private BigDecimal somarValores(List<CustoServicoEntity> custos) {
        return custos.stream()
                .map(CustoServicoEntity::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<ItemServicoRequest> incluirMaoDeObra(
            List<ItemServicoRequest> itens,
            List<CustoServicoEntity> custos
    ) {
        List<ItemServicoRequest> resultado = new ArrayList<>();
        if (itens != null) {
            resultado.addAll(itens);
        }
        custos.stream().map(this::converterParaItemServico).forEach(resultado::add);
        return resultado;
    }

    private List<ItemServicoRequest> preservarMaoDeObraExistente(
            List<ItemServicoRequest> itens,
            List<ItensServicoResponse> maoDeObra
    ) {
        List<ItemServicoRequest> resultado = incluirMaoDeObra(itens, List.of());
        maoDeObra.stream().map(this::converterParaItemServico).forEach(resultado::add);
        return resultado;
    }

    private ItemServicoRequest converterParaItemServico(CustoServicoEntity custo) {
        String descricao = custo.getServico();
        if (custo.getObservacao() != null && !custo.getObservacao().isBlank()) {
            descricao += LABOR_OBSERVATION_SEPARATOR + custo.getObservacao().trim();
        }
        descricao += LABOR_ITEM_PREFIX + custo.getId() + "]]";
        return criarItemServico(descricao, 1, custo.getValor());
    }

    private ItemServicoRequest converterParaItemServico(ItensServicoResponse item) {
        return criarItemServico(item.getDescricao(), item.getQuantidade(), item.getValorUnidade());
    }

    private ItemServicoRequest criarItemServico(String descricao, Integer quantidade, BigDecimal valor) {
        ItemServicoRequest item = new ItemServicoRequest();
        item.setDescricao(descricao);
        item.setQuantidade(quantidade);
        item.setValorUnidade(valor);
        item.setValorTotal(valor.multiply(BigDecimal.valueOf(quantidade)));
        return item;
    }

    private CustoServicoResponse converterParaCustoServico(ItensServicoResponse item) {
        Matcher matcher = LABOR_ITEM_SUFFIX.matcher(item.getDescricao());
        if (!matcher.find()) {
            throw new IllegalArgumentException("Item de mão de obra armazenado com identificador inválido.");
        }
        Long id = Long.valueOf(matcher.group(1));
        String descricao = item.getDescricao().substring(0, matcher.start()).trim();
        int separadorObservacao = descricao.lastIndexOf(LABOR_OBSERVATION_SEPARATOR);

        CustoServicoResponse response = new CustoServicoResponse();
        response.setId(id);
        response.setServico(separadorObservacao < 0
                ? descricao
                : descricao.substring(0, separadorObservacao));
        response.setObservacao(separadorObservacao < 0
                ? null
                : descricao.substring(separadorObservacao + LABOR_OBSERVATION_SEPARATOR.length()));
        response.setValor(item.getValorUnidade());
        return response;
    }

    private Long extrairIdMaoDeObra(String descricao) {
        if (descricao == null) {
            return null;
        }
        Matcher matcher = LABOR_ITEM_SUFFIX.matcher(descricao);
        return matcher.find() ? Long.valueOf(matcher.group(1)) : null;
    }
}

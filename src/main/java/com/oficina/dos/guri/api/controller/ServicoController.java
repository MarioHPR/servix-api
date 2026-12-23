package com.oficina.dos.guri.api.controller;


import com.oficina.dos.guri.api.dto.request.ServicoRequest;
import com.oficina.dos.guri.api.dto.response.AgendaItemResponse;
import com.oficina.dos.guri.api.dto.response.PagamentoServicoResponse;
import com.oficina.dos.guri.api.dto.response.SaldoPagamentoResponse;
import com.oficina.dos.guri.api.dto.request.PagamentoServicoRequest;
import com.oficina.dos.guri.api.dto.response.ServicoResponse;
import jakarta.validation.Valid;
import com.oficina.dos.guri.api.service.ServicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService service;

    @GetMapping("/agenda")
    public ResponseEntity<List<AgendaItemResponse>> getAgenda(@RequestParam LocalDate data) {
        return ResponseEntity.ok(service.getAgenda(data));
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<ServicoResponse>> getTodosServicosPorCliente(@PathVariable Long idCliente) {
        return ResponseEntity.ok(service.getTodosServicosCliente(idCliente));
    }

    @GetMapping("/veiculo/{idVeiculo}")
    public ResponseEntity<List<ServicoResponse>> getTodosServicosPorVeiculo(@PathVariable Long idVeiculo) {
        return ResponseEntity.ok(service.getTodosServicosPorVeiculo(idVeiculo));
    }

    @GetMapping("/{idServico}")
    public ResponseEntity<ServicoResponse> getServicoPorId(@PathVariable Long idServico) {
        return ResponseEntity.ok(service.getServicoPorId(idServico));
    }

    @GetMapping("/{idServico}/saldo-pagamento")
    public ResponseEntity<SaldoPagamentoResponse> buscarSaldoPagamento(@PathVariable Long idServico) {
        return ResponseEntity.ok(service.buscarSaldoPagamento(idServico));
    }

    @PostMapping
    public ResponseEntity<Long> criarServico(@Valid @RequestBody ServicoRequest request) {
        Long idServico = service.criarServico(request);
        return ResponseEntity.ok(idServico);
    }

    @PutMapping("/{idServico}")
    public ResponseEntity<Void> atualizarServico(
            @PathVariable Long idServico,
            @Valid @RequestBody ServicoRequest request
    ) {
        service.atualizarServico(idServico, request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{idServico}/status/{codigoStatus}")
    public ResponseEntity<PagamentoServicoResponse> atualizarStatusServico(
            @PathVariable Long idServico,
            @PathVariable String codigoStatus,
            @RequestBody(required = false) PagamentoServicoRequest pagamento
    ) {
        PagamentoServicoResponse resultado = service.atualizarStatusServico(idServico, codigoStatus, pagamento);
        if (resultado != null) {
            return ResponseEntity.ok(resultado);
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{idServico}")
    public ResponseEntity<Void> deletarServico(@PathVariable Long idServico) {
        service.deletarServico(idServico);
        return ResponseEntity.noContent().build();
    }
}

package com.oficina.dos.guri.api.controller;

import com.oficina.dos.guri.api.dto.request.CaixaRequest;
import com.oficina.dos.guri.api.dto.response.CaixaResponse;
import com.oficina.dos.guri.api.service.CaixaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/caixa")
@RequiredArgsConstructor
public class CaixaController {

    private final CaixaService caixaService;

    @GetMapping
    public ResponseEntity<Page<CaixaResponse>> buscarMovimentacoes(
            @RequestParam(required = false) LocalDateTime dataInicio,
            @RequestParam(required = false) LocalDateTime dataFim,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) String tipoMovimentacao,
            @RequestParam(required = false) Long idServico,
            @RequestParam(required = false) BigDecimal valorMinimo,
            @RequestParam(required = false) BigDecimal valorMaximo,
            @RequestParam(required = false) String descricao,
            @PageableDefault(size = 20, sort = "dataMovimentacao", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(caixaService.buscarMovimentacoesCaixa(
                dataInicio,
                dataFim,
                mes,
                ano,
                tipoMovimentacao,
                idServico,
                valorMinimo,
                valorMaximo,
                descricao,
                pageable
        ));
    }

    @PostMapping
    public ResponseEntity<Long> inserirMovimentacao(@RequestBody CaixaRequest request) {
        Long id = caixaService.inserirMovimentacaoCaixa(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizarMovimentacao(
            @PathVariable Long id,
            @RequestBody CaixaRequest request
    ) {
        caixaService.atualizarMovimentacaoCaixa(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagarMovimentacao(@PathVariable Long id) {
        caixaService.deleteCaixa(id);
        return ResponseEntity.noContent().build();
    }
}

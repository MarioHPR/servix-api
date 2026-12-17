package com.oficina.dos.guri.api.controller;

import com.oficina.dos.guri.api.dto.request.CustoServicoRequest;
import com.oficina.dos.guri.api.dto.response.CustoServicoResponse;
import com.oficina.dos.guri.api.service.CustoServicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/custos-servico")
@RequiredArgsConstructor
public class CustoServicoController {

    private final CustoServicoService service;

    @GetMapping
    public ResponseEntity<List<CustoServicoResponse>> buscarCustoServicos(
            @RequestParam(required = false) String servico) {
        List<CustoServicoResponse> response = service.listarCustosServicos(servico);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CustoServicoResponse> criarCustoServico(@RequestBody CustoServicoRequest request) {
        CustoServicoResponse response = service.criarNovoCustoServico(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizarCustoServico(@PathVariable Long id, @RequestBody CustoServicoRequest request) {
        service.atualizarCustoServico(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCustoServico(@PathVariable Long id){
        service.deletarCustoServico(id);
        return ResponseEntity.noContent().build();
    }

}

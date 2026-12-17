package com.oficina.dos.guri.api.controller;

import com.oficina.dos.guri.api.dto.response.AgendaServicoResponse;
import com.oficina.dos.guri.api.service.AgendaServicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/agenda-servico")
@RequiredArgsConstructor
public class AgendaServicoController {

    private final AgendaServicoService agendaServicoService;

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarAgendaServico(@PathVariable Long id) {
        agendaServicoService.deletarAgendaServico(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{idServico}/status")
    public ResponseEntity<Void> atualizarStatusAgendaServico(@PathVariable Long idServico, @RequestBody boolean flgFinalizado) {
        agendaServicoService.atualizarStatusAgendaServico(idServico, flgFinalizado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<AgendaServicoResponse>> listarAgendasServicos(@RequestParam LocalDate data) {
        List<AgendaServicoResponse> agendas = agendaServicoService.buscarServicosMes(data);
        return ResponseEntity.ok(agendas);
    }

}

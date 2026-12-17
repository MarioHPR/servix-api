package com.oficina.dos.guri.api.controller;

import com.oficina.dos.guri.api.dto.PlacaDto;
import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import com.oficina.dos.guri.api.service.BuscadorDadosCarroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/placa")
@RequiredArgsConstructor
public class BuscadorPlacaController {

    private final BuscadorDadosCarroService buscadorDadosCarroService;
    @GetMapping("/{chave}")
    public ResponseEntity<DescricaoCarro> buscarDadosCarroPorChave(@PathVariable String chave) {
        return ResponseEntity.ok(buscadorDadosCarroService.buscarDadosCarroPorChave(chave));
    }

    @PostMapping
    public ResponseEntity<DescricaoCarro> buscarDadosCarroPorPlaca(@RequestBody PlacaDto placaDto) {
        return ResponseEntity.ok(buscadorDadosCarroService.buscarDadosCarroPorPlaca(placaDto.getPlaca()));
    }

}

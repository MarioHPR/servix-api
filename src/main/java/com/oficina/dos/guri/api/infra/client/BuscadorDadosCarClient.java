package com.oficina.dos.guri.api.infra.client;

import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(value = "buscador-dados-car", url = "${client.buscador-dados-car.url}")
public interface BuscadorDadosCarClient {

    @GetMapping(value = "/{chave}", produces = MediaType.APPLICATION_JSON_VALUE)
    DadosCarro buscarDadosCarPorChave(
            @PathVariable String chave,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    );
}

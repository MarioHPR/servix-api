package com.oficina.dos.guri.api.infra.client;

import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(value = "buscador-dados-car-url2", url = "${client.buscador-dados-car.url2}")
public interface BuscadorDadosCarUrl2Client {

    @GetMapping(value = "/{placa}", produces = MediaType.APPLICATION_JSON_VALUE)
    DescricaoCarro buscarDadosCarPorPlaca(
            @PathVariable("placa") String placa,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    );
}

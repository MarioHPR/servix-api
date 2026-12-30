package com.oficina.dos.guri.api.infra.client;

import com.oficina.dos.guri.api.dto.PlacaDto;
import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import com.oficina.dos.guri.api.infra.client.response.PlacaChave;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BuscadorDadosCarRestClient {

    private final RestClient restClient;

    public BuscadorDadosCarRestClient(
            @Value("${client.buscador-dados-car.url}") String url
    ) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    public DadosCarro buscarDadosCarPorChave(String chave, String token) {
        return restClient.get()
                .uri("/{chave}", chave)
                .headers(headers -> headers.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(DadosCarro.class);
    }

    public PlacaChave buscarDadosCar(PlacaDto placaDto) {
        return restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(placaDto)
                .retrieve()
                .body(PlacaChave.class);
    }
}

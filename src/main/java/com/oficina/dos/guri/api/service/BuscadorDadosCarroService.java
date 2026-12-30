package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.PlacaDto;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarRestClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarUrl2Client;
import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import com.oficina.dos.guri.api.infra.client.response.PlacaChave;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class BuscadorDadosCarroService {

    private final BuscadorDadosCarClient buscadorDadosCarroClient;
    private final BuscadorDadosCarRestClient buscadorDadosCarRestClient;
    private final BuscadorDadosCarUrl2Client buscadorDadosCarUrl2Client;
    private final String buscadorDadosCarToken;

    public BuscadorDadosCarroService(
            BuscadorDadosCarClient buscadorDadosCarroClient,
            BuscadorDadosCarRestClient buscadorDadosCarRestClient,
            BuscadorDadosCarUrl2Client buscadorDadosCarUrl2Client,
            @Value("${client.buscador-dados-car.token:}") String buscadorDadosCarToken
    ) {
        this.buscadorDadosCarroClient = buscadorDadosCarroClient;
        this.buscadorDadosCarRestClient = buscadorDadosCarRestClient;
        this.buscadorDadosCarUrl2Client = buscadorDadosCarUrl2Client;
        this.buscadorDadosCarToken = buscadorDadosCarToken;
    }

    public DescricaoCarro buscarDadosCarroPorPlaca(String placa) {
        PlacaDto placaDto = criarPlacaDto(placa);
        try {
            PlacaChave chave = buscadorDadosCarRestClient.buscarDadosCar(placaDto);
            if (chave == null || !chave.isStatus()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Placa não encontrada");
            }
            if (chave.getId() == null || chave.getId().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "O serviço externo não retornou o identificador do veículo"
                );
            }
            return buscarDadosCarroPorChave(chave.getId());
        } catch (FeignException | RestClientException | ResponseStatusException exception) {
            DescricaoCarro descricaoCarro = buscadorDadosCarUrl2Client.buscarDadosCarPorPlaca(
                    placaDto.getPlaca().replace("-", ""),
                    buscadorDadosCarToken
            );
            if (descricaoCarro == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "O serviço alternativo não retornou os dados do veículo"
                );
            }
            return descricaoCarro;
        }
    }

    public DescricaoCarro buscarDadosCarroPorChave(String chave) {
        try {
            return validarDadosCarro(
                    buscadorDadosCarRestClient.buscarDadosCarPorChave(chave)
            );
        } catch (RestClientException | ResponseStatusException restClientException) {
            DadosCarro dadosCarro = buscadorDadosCarroClient.buscarDadosCarPorChave(
                    chave
            );
            return validarDadosCarro(dadosCarro);
        }
    }

    private DescricaoCarro validarDadosCarro(DadosCarro dadosCarro) {
        if (dadosCarro == null || dadosCarro.getData() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "O serviço externo não retornou os dados do veículo");
        }
        return dadosCarro.getData();
    }

    public PlacaChave buscarDadosCarro(String placa) {
        return buscadorDadosCarRestClient.buscarDadosCar(criarPlacaDto(placa));
    }

    private PlacaDto criarPlacaDto(String placa) {
        String placaNormalizada = placa == null ? "" : placa.trim().toUpperCase(Locale.ROOT);
        if (!placaNormalizada.matches("[A-Z0-9]{3}-?[A-Z0-9]{4}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A placa deve seguir o formato ABC-1234");
        }

        String placaSemHifen = placaNormalizada.replace("-", "");
        return new PlacaDto(
                placaSemHifen.substring(0, 3) + "-" + placaSemHifen.substring(3)
        );
    }
}

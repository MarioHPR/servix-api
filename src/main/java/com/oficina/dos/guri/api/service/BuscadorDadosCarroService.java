package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.PlacaDto;
import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import com.oficina.dos.guri.api.infra.client.response.PlacaChave;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarRestClient;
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
    private volatile String tokenAtual;

    public BuscadorDadosCarroService(
            BuscadorDadosCarClient buscadorDadosCarroClient,
            BuscadorDadosCarRestClient buscadorDadosCarRestClient,
            @Value("${client.buscador-dados-car.token:}") String tokenInicial
    ) {
        this.buscadorDadosCarroClient = buscadorDadosCarroClient;
        this.buscadorDadosCarRestClient = buscadorDadosCarRestClient;
        this.tokenAtual = tokenInicial;
    }

    public DescricaoCarro buscarDadosCarroPorPlaca(String placa) {
        PlacaDto placaDto = criarPlacaDto(placa);
        String tokenTentado = tokenAtual;

        if (tokenTentado == null || tokenTentado.isBlank()) {
            tokenTentado = atualizarToken(placaDto, tokenTentado);
        }

        try {
            return buscarDadosCarroPorChave(tokenTentado, tokenTentado);
        } catch (FeignException | ResponseStatusException exception) {
            String tokenAtualizado = atualizarToken(placaDto, tokenTentado);
            return buscarDadosCarroPorChave(tokenAtualizado, tokenAtualizado);
        }
    }

    public DescricaoCarro buscarDadosCarroPorChave(String chave) {
        String token = tokenAtual;
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "O token da API externa não está configurado"
            );
        }
        return buscarDadosCarroPorChave(chave, token);
    }

    private DescricaoCarro buscarDadosCarroPorChave(String chave, String token) {
        try {
            return validarDadosCarro(
                    buscadorDadosCarRestClient.buscarDadosCarPorChave(chave, token)
            );
        } catch (RestClientException | ResponseStatusException restClientException) {
            DadosCarro dadosCarro = buscadorDadosCarroClient.buscarDadosCarPorChave(
                    chave,
                    "Bearer " + token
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

    private synchronized String atualizarToken(PlacaDto placaDto, String tokenQueFalhou) {
        if (tokenAtual != null
                && !tokenAtual.isBlank()
                && !tokenAtual.equals(tokenQueFalhou)) {
            return tokenAtual;
        }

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

        tokenAtual = chave.getId();
        return tokenAtual;
    }
}

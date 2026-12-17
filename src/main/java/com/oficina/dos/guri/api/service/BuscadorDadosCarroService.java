package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.PlacaDto;
import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import com.oficina.dos.guri.api.infra.client.response.PlacaChave;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarRestClient;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@AllArgsConstructor
public class BuscadorDadosCarroService {

    private final BuscadorDadosCarClient buscadorDadosCarroClient;
    private final BuscadorDadosCarRestClient buscadorDadosCarRestClient;

    public DescricaoCarro buscarDadosCarroPorPlaca(String placa) {
        PlacaChave chave = buscarDadosCarro(placa);
        if (chave == null || !chave.isStatus()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Placa não encontrada");
        }
        if (chave.getId() == null || chave.getId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "O serviço externo não retornou o identificador do veículo");
        }
        return buscarDadosCarroPorChave(chave.getId());
    }

    public DescricaoCarro buscarDadosCarroPorChave(String chave) {
        DadosCarro dadosCarro = buscadorDadosCarroClient.buscarDadosCarPorChave(chave);
        if (dadosCarro == null || dadosCarro.getData() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "O serviço externo não retornou os dados do veículo");
        }
        return dadosCarro.getData();
    }

    public PlacaChave buscarDadosCarro(String placa) {
        String placaNormalizada = placa == null ? "" : placa.trim().toUpperCase(Locale.ROOT);
        if (!placaNormalizada.matches("[A-Z0-9]{3}-?[A-Z0-9]{4}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A placa deve seguir o formato ABC-1234");
        }

        String placaSemHifen = placaNormalizada.replace("-", "");
        var placaDto = new PlacaDto(
                placaSemHifen.substring(0, 3) + "-" + placaSemHifen.substring(3)
        );
        return buscadorDadosCarRestClient.buscarDadosCar(placaDto);
    }
}

package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarRestClient;
import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import com.oficina.dos.guri.api.infra.client.response.PlacaChave;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscadorDadosCarroServiceTest {

    @Mock
    private BuscadorDadosCarClient buscadorDadosCarClient;

    @Mock
    private BuscadorDadosCarRestClient buscadorDadosCarRestClient;

    private BuscadorDadosCarroService service;

    @BeforeEach
    void setUp() {
        service = new BuscadorDadosCarroService(
                buscadorDadosCarClient,
                buscadorDadosCarRestClient,
                "token-inicial"
        );
    }

    @Test
    void refreshesTokenAfterBothGetClientsFailAndReusesItForNextPlate() {
        DescricaoCarro descricaoCarro = new DescricaoCarro();
        DadosCarro dadosCarro = new DadosCarro();
        dadosCarro.setData(descricaoCarro);

        when(buscadorDadosCarRestClient.buscarDadosCarPorChave("token-inicial", "token-inicial"))
                .thenReturn(null);
        when(buscadorDadosCarClient.buscarDadosCarPorChave(
                "token-inicial",
                "Bearer token-inicial"
        )).thenReturn(null);
        when(buscadorDadosCarRestClient.buscarDadosCar(any()))
                .thenReturn(PlacaChave.builder().status(true).id("token-atualizado").build());
        when(buscadorDadosCarRestClient.buscarDadosCarPorChave(
                "token-atualizado",
                "token-atualizado"
        )).thenReturn(dadosCarro);

        assertSame(descricaoCarro, service.buscarDadosCarroPorPlaca("ABC-1234"));
        assertSame(descricaoCarro, service.buscarDadosCarroPorPlaca("XYZ-9876"));

        verify(buscadorDadosCarRestClient).buscarDadosCar(
                argThat(placa -> "ABC-1234".equals(placa.getPlaca()))
        );
        verify(buscadorDadosCarClient).buscarDadosCarPorChave(
                "token-inicial",
                "Bearer token-inicial"
        );
        verify(buscadorDadosCarRestClient, times(2)).buscarDadosCarPorChave(
                "token-atualizado",
                "token-atualizado"
        );
        verify(buscadorDadosCarClient, never()).buscarDadosCarPorChave(
                "token-atualizado",
                "Bearer token-atualizado"
        );
    }

    @Test
    void fallsBackToFeignWhenRestClientGetFails() {
        DescricaoCarro descricaoCarro = new DescricaoCarro();
        DadosCarro dadosCarro = new DadosCarro();
        dadosCarro.setData(descricaoCarro);

        when(buscadorDadosCarRestClient.buscarDadosCarPorChave(
                "token-inicial",
                "token-inicial"
        )).thenThrow(new org.springframework.web.client.ResourceAccessException("connection failed"));
        when(buscadorDadosCarClient.buscarDadosCarPorChave(
                "token-inicial",
                "Bearer token-inicial"
        )).thenReturn(dadosCarro);

        assertSame(descricaoCarro, service.buscarDadosCarroPorPlaca("ABC-1234"));

        verify(buscadorDadosCarClient).buscarDadosCarPorChave(
                "token-inicial",
                "Bearer token-inicial"
        );
        verify(buscadorDadosCarRestClient, never()).buscarDadosCar(any());
    }

    @Test
    void rejectsInvalidPlateWithoutCallingExternalServices() {
        assertThrows(
                ResponseStatusException.class,
                () -> service.buscarDadosCarroPorPlaca("placa-inválida")
        );

        verifyNoInteractions(buscadorDadosCarClient, buscadorDadosCarRestClient);
    }
}

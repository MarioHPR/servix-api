package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarRestClient;
import com.oficina.dos.guri.api.infra.client.BuscadorDadosCarUrl2Client;
import com.oficina.dos.guri.api.infra.client.response.DadosCarro;
import com.oficina.dos.guri.api.infra.client.response.DescricaoCarro;
import com.oficina.dos.guri.api.infra.client.response.PlacaChave;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscadorDadosCarroServiceTest {

    @Mock
    private BuscadorDadosCarClient buscadorDadosCarClient;

    @Mock
    private BuscadorDadosCarRestClient buscadorDadosCarRestClient;

    @Mock
    private BuscadorDadosCarUrl2Client buscadorDadosCarUrl2Client;

    private BuscadorDadosCarroService service;

    @BeforeEach
    void setUp() {
        service = new BuscadorDadosCarroService(
                buscadorDadosCarClient,
                buscadorDadosCarRestClient,
                buscadorDadosCarUrl2Client,
                "token-api"
        );
    }

    @Test
    void postsPlateAndUsesReturnedKeyForGet() {
        DescricaoCarro descricaoCarro = new DescricaoCarro();
        DadosCarro dadosCarro = new DadosCarro();
        dadosCarro.setData(descricaoCarro);

        when(buscadorDadosCarRestClient.buscarDadosCar(any()))
                .thenReturn(
                        PlacaChave.builder().status(true).id("chave-abc").build(),
                        PlacaChave.builder().status(true).id("chave-xyz").build()
                );
        when(buscadorDadosCarRestClient.buscarDadosCarPorChave("chave-abc")).thenReturn(dadosCarro);
        when(buscadorDadosCarRestClient.buscarDadosCarPorChave("chave-xyz")).thenReturn(dadosCarro);

        assertSame(descricaoCarro, service.buscarDadosCarroPorPlaca("ABC-1234"));
        assertSame(descricaoCarro, service.buscarDadosCarroPorPlaca("XYZ-9876"));

        verify(buscadorDadosCarRestClient).buscarDadosCar(
                argThat(placa -> "ABC-1234".equals(placa.getPlaca()))
        );
        verify(buscadorDadosCarRestClient).buscarDadosCar(
                argThat(placa -> "XYZ-9876".equals(placa.getPlaca()))
        );
        verify(buscadorDadosCarRestClient).buscarDadosCarPorChave("chave-abc");
        verify(buscadorDadosCarRestClient).buscarDadosCarPorChave("chave-xyz");
        verifyNoInteractions(buscadorDadosCarClient, buscadorDadosCarUrl2Client);
    }

    @Test
    void fallsBackToFeignGetWithoutAuthorizationWhenRestClientGetFails() {
        DescricaoCarro descricaoCarro = new DescricaoCarro();
        DadosCarro dadosCarro = new DadosCarro();
        dadosCarro.setData(descricaoCarro);

        when(buscadorDadosCarRestClient.buscarDadosCar(any()))
                .thenReturn(PlacaChave.builder().status(true).id("chave-gerada").build());
        when(buscadorDadosCarRestClient.buscarDadosCarPorChave("chave-gerada"))
                .thenThrow(new ResourceAccessException("connection failed"));
        when(buscadorDadosCarClient.buscarDadosCarPorChave("chave-gerada")).thenReturn(dadosCarro);

        assertSame(descricaoCarro, service.buscarDadosCarroPorPlaca("ABC-1234"));

        verify(buscadorDadosCarClient).buscarDadosCarPorChave("chave-gerada");
        verify(buscadorDadosCarRestClient).buscarDadosCar(any());
        verifyNoInteractions(buscadorDadosCarUrl2Client);
    }

    @Test
    void fallsBackToFeignWhenDirectKeyLookupFails() {
        DescricaoCarro descricaoCarro = new DescricaoCarro();
        DadosCarro dadosCarro = new DadosCarro();
        dadosCarro.setData(descricaoCarro);

        when(buscadorDadosCarRestClient.buscarDadosCarPorChave("chave-direta"))
                .thenThrow(new ResourceAccessException("connection failed"));
        when(buscadorDadosCarClient.buscarDadosCarPorChave("chave-direta")).thenReturn(dadosCarro);

        assertSame(descricaoCarro, service.buscarDadosCarroPorChave("chave-direta"));

        verify(buscadorDadosCarClient).buscarDadosCarPorChave("chave-direta");
        verify(buscadorDadosCarRestClient, never()).buscarDadosCar(any());
    }

    @Test
    void rejectsInvalidPlateWithoutCallingExternalServices() {
        assertThrows(
                ResponseStatusException.class,
                () -> service.buscarDadosCarroPorPlaca("placa-inválida")
        );

        verifyNoInteractions(buscadorDadosCarClient, buscadorDadosCarRestClient, buscadorDadosCarUrl2Client);
    }

    @Test
    void fallsBackToUrl2AndReturnsFuelWhenPrimaryProviderFails() {
        DescricaoCarro descricaoCarro = new DescricaoCarro();
        descricaoCarro.setPlaca("IPJ4G94");
        descricaoCarro.setCombustivel("Gasolina");

        when(buscadorDadosCarRestClient.buscarDadosCar(any()))
                .thenReturn(PlacaChave.builder().status(true).id("chave-gerada").build());
        when(buscadorDadosCarRestClient.buscarDadosCarPorChave("chave-gerada")).thenReturn(null);
        when(buscadorDadosCarUrl2Client.buscarDadosCarPorPlaca("IPJ4G94", "token-api"))
                .thenReturn(descricaoCarro);

        DescricaoCarro resultado = service.buscarDadosCarroPorPlaca("IPJ-4G94");

        assertSame(descricaoCarro, resultado);
        assertEquals("Gasolina", resultado.getCombustivel());
        verify(buscadorDadosCarUrl2Client).buscarDadosCarPorPlaca("IPJ4G94", "token-api");
    }
}

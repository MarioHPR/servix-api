package com.oficina.dos.guri.api.dto.request;

import com.oficina.dos.guri.api.dto.Cliente;
import com.oficina.dos.guri.api.dto.StatusDTO;
import com.oficina.dos.guri.api.dto.response.VeiculoResponse;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ServicoRequest {
    private VeiculoResponse veiculo;
    private Cliente cliente;
    private StatusDTO status;
    private String tipoServico;
    private BigDecimal valorMaoDeObra;
    private LocalDateTime dataOrdem;
    private LocalDateTime dataOrcamento;
    private LocalDateTime dataFinalizado;
    @Size(max = 255)
    private String observacao;
    private List<ItemServicoRequest> itensServico;
    private List<Long> custosMaoDeObraIds;
}

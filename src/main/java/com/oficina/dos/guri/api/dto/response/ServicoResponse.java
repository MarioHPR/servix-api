package com.oficina.dos.guri.api.dto.response;

import com.oficina.dos.guri.api.dto.Cliente;
import com.oficina.dos.guri.api.dto.StatusDTO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ServicoResponse {
    private Long idServico;
    private VeiculoResponse veiculo;
    private Cliente cliente;
    private StatusDTO status;
    private String tipoServico;
    private BigDecimal valorMaoDeObra;
    private LocalDateTime dataOrdem;
    private LocalDateTime dataOrcamento;
    private LocalDateTime dataFinalizado;
    private String observacao;
    private List<ItensServicoResponse> itensServico;
    private List<CustoServicoResponse> custosMaoDeObra;

}

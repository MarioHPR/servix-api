package com.oficina.dos.guri.api.infra.enums;

public enum SituacaoServico {
    ABERTO("ABERTO", "Serviço aberto / aguardando início"),
    EM_ANDAMENTO("EM_ANDAMENTO", "Serviço em andamento"),
    AGUARD_PECAS("AGUARD_PECAS", "Aguardando peças"),
    CANCELADO("CANCELADO", "Serviço cancelado"),
    AGUARDANDO_PAGAMENTO("AGUARDANDO_PAGAMENTO", "Serviço concluído, aguardando pagamento"),
    PAGO("PAGO", "Serviço concluído e pago"),
    PAGO_NAO_ENTREGUE("PAGO_NAO_ENTREGUE", "Pago e não entregue");

    private final String codigo;
    private final String descricao;

    SituacaoServico(String codigo, String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }
}

package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.response.ItensServicoResponse;
import com.oficina.dos.guri.api.model.ServicoEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ServicoFinanceiro {
    private static final Pattern LABOR_ITEM_SUFFIX = Pattern.compile(" \\[\\[MO:(\\d+)]]$");

    private ServicoFinanceiro() {}

    public static ItemMaoDeObra parseItemMaoDeObra(String descricao) {
        if (descricao == null) return null;
        Matcher matcher = LABOR_ITEM_SUFFIX.matcher(descricao);
        if (!matcher.find()) return null;
        return new ItemMaoDeObra(
                Long.valueOf(matcher.group(1)),
                descricao.substring(0, matcher.start()).trim()
        );
    }

    public static boolean isItemMaoDeObra(String descricao) {
        return parseItemMaoDeObra(descricao) != null;
    }

    public static BigDecimal valorMaoDeObra(ServicoEntity servico) {
        return servico.getValorMaoDeObra() == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(servico.getValorMaoDeObra());
    }

    public static BigDecimal valorPecas(List<ItensServicoResponse> itens) {
        return itens.stream()
                .filter(item -> !isItemMaoDeObra(item.getDescricao()))
                .map(ItensServicoResponse::getValorTotal)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal valorTotal(ServicoEntity servico, List<ItensServicoResponse> itens) {
        return valorMaoDeObra(servico).add(valorPecas(itens));
    }

    public static PagamentoDistribuido distribuirPagamento(
            BigDecimal valorAplicado,
            BigDecimal saldoMaoDeObra
    ) {
        BigDecimal maoDeObra = valorAplicado.min(saldoMaoDeObra.max(BigDecimal.ZERO));
        return new PagamentoDistribuido(maoDeObra, valorAplicado.subtract(maoDeObra));
    }

    public record ItemMaoDeObra(Long idCusto, String descricao) {}

    public record PagamentoDistribuido(BigDecimal maoDeObra, BigDecimal pecas) {}
}

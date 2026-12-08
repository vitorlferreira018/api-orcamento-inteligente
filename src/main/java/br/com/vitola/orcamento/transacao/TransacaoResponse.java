package br.com.vitola.orcamento.transacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoResponse(Long id, String descricao, BigDecimal valor, TipoTransacao tipo,
                                String categoria, LocalDate data) {
    public static TransacaoResponse from(Transacao t) {
        return new TransacaoResponse(t.getId(), t.getDescricao(), t.getValor(), t.getTipo(),
                t.getCategoria(), t.getData());
    }
}

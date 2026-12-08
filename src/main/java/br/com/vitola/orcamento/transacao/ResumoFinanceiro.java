package br.com.vitola.orcamento.transacao;

import java.math.BigDecimal;
import java.util.List;

public record ResumoFinanceiro(BigDecimal receitas, BigDecimal despesas, BigDecimal saldo,
                               long quantidadeTransacoes, List<TransacaoResponse> transacoes) {}

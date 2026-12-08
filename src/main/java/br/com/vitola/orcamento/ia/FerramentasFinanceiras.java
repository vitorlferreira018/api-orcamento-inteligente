package br.com.vitola.orcamento.ia;

import br.com.vitola.orcamento.transacao.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class FerramentasFinanceiras {
    private final TransacaoService transacaoService;

    public FerramentasFinanceiras(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @Tool(description = "Registra uma receita ou despesa no orçamento financeiro. Use RECEITA para dinheiro recebido e DESPESA para dinheiro gasto.")
    public TransacaoResponse registrarTransacao(
            @ToolParam(description = "Descrição objetiva da movimentação") String descricao,
            @ToolParam(description = "Valor positivo em reais, usando ponto decimal") BigDecimal valor,
            @ToolParam(description = "Tipo da movimentação: RECEITA ou DESPESA") String tipo,
            @ToolParam(description = "Categoria, por exemplo alimentação, moradia, salário ou transporte") String categoria,
            @ToolParam(description = "Data no formato ISO yyyy-MM-dd") String data) {
        TipoTransacao tipoEnum = TipoTransacao.valueOf(tipo.trim().toUpperCase());
        return transacaoService.criar(new TransacaoRequest(descricao, valor, tipoEnum, categoria, LocalDate.parse(data)));
    }

    @Tool(description = "Consulta o resumo financeiro do período informado, incluindo receitas, despesas e saldo.")
    public ResumoFinanceiro consultarResumo(
            @ToolParam(description = "Data inicial no formato yyyy-MM-dd") String inicio,
            @ToolParam(description = "Data final no formato yyyy-MM-dd") String fim) {
        return transacaoService.resumo(LocalDate.parse(inicio), LocalDate.parse(fim));
    }

    @Tool(description = "Lista as movimentações financeiras registradas no orçamento.")
    public java.util.List<TransacaoResponse> listarTransacoes() {
        return transacaoService.listar();
    }
}

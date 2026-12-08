package br.com.vitola.orcamento;

import br.com.vitola.orcamento.transacao.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:orcamento-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@Transactional
class ApiOrcamentoInteligenteApplicationTests {

    @Autowired
    private TransacaoService transacaoService;

    @Test
    void contextLoads() {
        assertNotNull(transacaoService);
    }

    @Test
    void calculaReceitasDespesasESaldoDoPeriodo() {
        LocalDate hoje = LocalDate.now();
        transacaoService.criar(new TransacaoRequest("Salário", new BigDecimal("2500.00"),
                TipoTransacao.RECEITA, "Trabalho", hoje));
        transacaoService.criar(new TransacaoRequest("Mercado", new BigDecimal("350.50"),
                TipoTransacao.DESPESA, "Alimentação", hoje));

        ResumoFinanceiro resumo = transacaoService.resumo(hoje, hoje);

        assertEquals(new BigDecimal("2500.00"), resumo.receitas());
        assertEquals(new BigDecimal("350.50"), resumo.despesas());
        assertEquals(new BigDecimal("2149.50"), resumo.saldo());
        assertEquals(2, resumo.quantidadeTransacoes());
    }

    @Test
    void rejeitaValorNegativo() {
        TransacaoRequest request = new TransacaoRequest("Compra", new BigDecimal("-10.00"),
                TipoTransacao.DESPESA, "Outros", LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> transacaoService.criar(request));
    }
}

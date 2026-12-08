package br.com.vitola.orcamento.transacao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TransacaoService {
    private final TransacaoRepository repository;

    public TransacaoService(TransacaoRepository repository) {
        this.repository = repository;
    }

    public TransacaoResponse criar(TransacaoRequest request) {
        validar(request);
        Transacao t = new Transacao(request.descricao().trim(), request.valor(), request.tipo(),
                request.categoria().trim(), request.data());
        return TransacaoResponse.from(repository.save(t));
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar() {
        return repository.findAllByOrderByDataDescIdDesc().stream().map(TransacaoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscar(Long id) {
        return TransacaoResponse.from(repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação " + id + " não encontrada.")));
    }

    public TransacaoResponse atualizar(Long id, TransacaoRequest request) {
        validar(request);
        Transacao t = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação " + id + " não encontrada."));
        t.atualizar(request.descricao().trim(), request.valor(), request.tipo(),
                request.categoria().trim(), request.data());
        return TransacaoResponse.from(repository.save(t));
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Transação " + id + " não encontrada.");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ResumoFinanceiro resumo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new IllegalArgumentException("Informe um período válido: a data final deve ser igual ou posterior à inicial.");
        }
        List<Transacao> itens = repository.findByDataBetweenOrderByDataDesc(inicio, fim);
        BigDecimal receitas = somar(itens, TipoTransacao.RECEITA);
        BigDecimal despesas = somar(itens, TipoTransacao.DESPESA);
        return new ResumoFinanceiro(receitas, despesas, receitas.subtract(despesas), itens.size(),
                itens.stream().map(TransacaoResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public ResumoFinanceiro resumoAtual() {
        LocalDate hoje = LocalDate.now();
        return resumo(hoje.withDayOfMonth(1), hoje);
    }

    private void validar(TransacaoRequest request) {
        if (request == null || request.descricao() == null || request.descricao().isBlank()
                || request.descricao().length() > 120) {
            throw new IllegalArgumentException("A descrição é obrigatória e deve ter até 120 caracteres.");
        }
        if (request.valor() == null || request.valor().compareTo(BigDecimal.ZERO) <= 0
                || request.valor().scale() > 2 || request.valor().precision() - request.valor().scale() > 12) {
            throw new IllegalArgumentException("O valor deve ser positivo e ter no máximo duas casas decimais.");
        }
        if (request.tipo() == null) throw new IllegalArgumentException("O tipo deve ser RECEITA ou DESPESA.");
        if (request.categoria() == null || request.categoria().isBlank() || request.categoria().length() > 80) {
            throw new IllegalArgumentException("A categoria é obrigatória e deve ter até 80 caracteres.");
        }
        if (request.data() == null) throw new IllegalArgumentException("A data da movimentação é obrigatória.");
    }

    private BigDecimal somar(List<Transacao> itens, TipoTransacao tipo) {
        return itens.stream().filter(t -> t.getTipo() == tipo)
                .map(Transacao::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

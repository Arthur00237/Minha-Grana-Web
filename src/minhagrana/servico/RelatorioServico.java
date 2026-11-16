package minhagrana.servico;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import minhagrana.modelo.Lancamento;
import minhagrana.repositorio.DespesaRepositorio;
import minhagrana.repositorio.ReceitaRepositorio;

/**
 * Consolida receitas e despesas para o dashboard e o relatório.
 * Único lugar do sistema que calcula totais e saldo.
 */
public class RelatorioServico {

    private final ReceitaRepositorio receitas;
    private final DespesaRepositorio despesas;

    public RelatorioServico(ReceitaRepositorio receitas, DespesaRepositorio despesas) {
        this.receitas = receitas;
        this.despesas = despesas;
    }

    /** Todos os lançamentos, do mais recente para o mais antigo. */
    public List<Lancamento> listarLancamentos() {
        List<Lancamento> todos = new ArrayList<>();
        todos.addAll(receitas.listarTodas());
        todos.addAll(despesas.listarTodas());
        todos.sort(Comparator.comparing(Lancamento::getData)
                .thenComparingInt(Lancamento::getId)
                .reversed());
        return todos;
    }

    /** Os {@code limite} lançamentos mais recentes (dashboard). */
    public List<Lancamento> ultimosLancamentos(int limite) {
        List<Lancamento> todos = listarLancamentos();
        return todos.subList(0, Math.min(limite, todos.size()));
    }

    public ResumoFinanceiro resumo() {
        return new ResumoFinanceiro(
                somar(receitas.listarTodas()),
                somar(despesas.listarTodas()));
    }

    private BigDecimal somar(List<? extends Lancamento> lancamentos) {
        return lancamentos.stream()
                .map(Lancamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

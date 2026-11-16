package minhagrana.teste;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import minhagrana.app.Aplicacao;
import minhagrana.excecao.ValidacaoException;
import minhagrana.modelo.Categoria;
import minhagrana.modelo.Despesa;
import minhagrana.modelo.Lancamento;
import minhagrana.modelo.Receita;
import minhagrana.modelo.TipoLancamento;
import minhagrana.servico.ResumoFinanceiro;
import minhagrana.util.ConversorEntrada;
import minhagrana.util.FormatadorMoeda;

/**
 * Testes automatizados executados pelo main(). A parte de persistência é
 * escrita uma única vez e roda contra qualquer {@link Aplicacao}
 * (memória ou banco), o que também comprova que as implementações de
 * repositório são intercambiáveis (Princípio de Substituição de Liskov).
 */
public class SuiteDeTestes {

    private final Verificador v;

    public SuiteDeTestes(Verificador verificador) {
        this.v = verificador;
    }

    // ---------------------------------------------------------------
    // Testes que não dependem de persistência
    // ---------------------------------------------------------------

    public void testarDominio() {
        v.titulo("Domínio: Lancamento, Receita, Despesa, Categoria");
        LocalDate hoje = LocalDate.of(2026, 11, 16);
        Categoria alimentacao = new Categoria(1, "Alimentacao");

        Receita receita = new Receita(new BigDecimal("2500.00"), hoje, "Salario", "Empresa XYZ");
        Despesa despesa = new Despesa(new BigDecimal("35.00"), hoje, "Almoco", alimentacao);

        v.igual("Receita informa tipo RECEITA", TipoLancamento.RECEITA, receita.getTipo());
        v.igual("Despesa informa tipo DESPESA", TipoLancamento.DESPESA, despesa.getTipo());
        v.igualNumero("Receita tem valor com sinal positivo", "2500.00", receita.getValorComSinal());
        v.igualNumero("Despesa tem valor com sinal negativo", "-35.00", despesa.getValorComSinal());
        v.igual("Detalhe da receita é a origem", "Empresa XYZ", receita.getDetalhe());
        v.igual("Detalhe da despesa é a categoria", "Alimentacao", despesa.getDetalhe());

        v.lanca("Valor zero é recusado", ValidacaoException.class,
                () -> new Receita(BigDecimal.ZERO, hoje, "X", "Y"));
        v.lanca("Valor negativo é recusado", ValidacaoException.class,
                () -> new Despesa(new BigDecimal("-1"), hoje, "X", alimentacao));
        v.lanca("Descrição vazia é recusada", ValidacaoException.class,
                () -> new Receita(BigDecimal.TEN, hoje, "   ", "Y"));
        v.lanca("Data nula é recusada", ValidacaoException.class,
                () -> new Receita(BigDecimal.TEN, null, "X", "Y"));
        v.lanca("Receita sem origem é recusada", ValidacaoException.class,
                () -> new Receita(BigDecimal.TEN, hoje, "X", ""));
        v.lanca("Despesa sem categoria é recusada", ValidacaoException.class,
                () -> new Despesa(BigDecimal.TEN, hoje, "X", null));
        v.lanca("Categoria sem nome é recusada", ValidacaoException.class,
                () -> new Categoria("  "));
    }

    public void testarUtilitarios() {
        v.titulo("Utilitários: ConversorEntrada e FormatadorMoeda");
        v.igualNumero("\"35\" vira 35.00", "35.00", ConversorEntrada.paraValor("35"));
        v.igualNumero("\"35.5\" vira 35.50", "35.50", ConversorEntrada.paraValor("35.5"));
        v.igualNumero("\"35,5\" vira 35.50", "35.50", ConversorEntrada.paraValor("35,5"));
        v.igualNumero("\"1.234,56\" vira 1234.56", "1234.56", ConversorEntrada.paraValor("1.234,56"));
        v.igualNumero("\"R$ 10,00\" vira 10.00", "10.00", ConversorEntrada.paraValor("R$ 10,00"));
        v.lanca("Valor vazio é recusado", ValidacaoException.class, () -> ConversorEntrada.paraValor(""));
        v.lanca("Valor com letras é recusado", ValidacaoException.class, () -> ConversorEntrada.paraValor("abc"));
        v.igual("Data 16/11/2026 é lida", LocalDate.of(2026, 11, 16), ConversorEntrada.paraData("16/11/2026"));
        v.lanca("Data inexistente (31/02/2026) é recusada", ValidacaoException.class,
                () -> ConversorEntrada.paraData("31/02/2026"));
        v.lanca("Data em formato errado é recusada", ValidacaoException.class,
                () -> ConversorEntrada.paraData("2026-11-16"));
        v.igual("Moeda formatada em pt-BR", "R$ 1.234,56",
                FormatadorMoeda.formatar(new BigDecimal("1234.56")).replace(' ', ' '));
    }

    // ---------------------------------------------------------------
    // Testes de serviços + persistência (rodam em memória e no banco)
    // ---------------------------------------------------------------

    public void testarCategorias(Aplicacao app, String ambiente) {
        v.titulo("Categorias [" + ambiente + "]");
        String sufixo = String.valueOf(System.nanoTime());
        String nome = "Teste" + sufixo;

        int antes = app.categorias().listar().size();
        Categoria criada = app.categorias().cadastrar("  " + nome + "  ");
        v.verdadeiro("Categoria recebe id após salvar", criada.getId() > 0);
        v.igual("Nome é gravado sem espaços extras", nome, criada.getNome());
        v.igual("Lista cresce em 1", antes + 1, app.categorias().listar().size());

        v.lanca("Nome duplicado (ignorando maiúsculas) é recusado", ValidacaoException.class,
                () -> app.categorias().cadastrar(nome.toUpperCase()));
        v.lanca("Nome vazio é recusado", ValidacaoException.class,
                () -> app.categorias().cadastrar(""));

        app.despesas().cadastrar("Gasto", new BigDecimal("10.00"), LocalDate.now(), criada.getId());
        v.lanca("Categoria em uso não pode ser excluída", ValidacaoException.class,
                () -> app.categorias().excluir(criada.getId()));

        Categoria livre = app.categorias().cadastrar("Livre" + sufixo);
        app.categorias().excluir(livre.getId());
        v.igual("Categoria sem uso é excluída", antes + 1, app.categorias().listar().size());
        v.lanca("Excluir categoria inexistente é recusado", ValidacaoException.class,
                () -> app.categorias().excluir(livre.getId()));
    }

    public void testarLancamentosERelatorio(Aplicacao app, String ambiente) {
        v.titulo("Receitas, despesas e relatório [" + ambiente + "]");
        Categoria cat = app.categorias().cadastrar("Rel" + System.nanoTime());
        ResumoFinanceiro antes = app.relatorios().resumo();
        int lancamentosAntes = app.relatorios().listarLancamentos().size();

        LocalDate d1 = LocalDate.of(2031, 1, 10); // datas futuras: ficam no topo da ordenação
        LocalDate d2 = LocalDate.of(2031, 1, 11);
        LocalDate d3 = LocalDate.of(2031, 1, 12);

        Receita r1 = app.receitas().cadastrar("Salario", new BigDecimal("2500.00"), d1, "Empresa XYZ");
        Receita r2 = app.receitas().cadastrar("Freela", new BigDecimal("100.50"), d3, "Cliente");
        Despesa g1 = app.despesas().cadastrar("Almoco", new BigDecimal("35.00"), d2, cat.getId());
        Despesa g2 = app.despesas().cadastrar("Lanche", new BigDecimal("15.25"), d3, cat.getId());

        v.verdadeiro("Receita recebe id", r1.getId() > 0 && r2.getId() > 0);
        v.verdadeiro("Despesa recebe id", g1.getId() > 0 && g2.getId() > 0);
        v.lanca("Despesa com categoria inexistente é recusada", ValidacaoException.class,
                () -> app.despesas().cadastrar("X", BigDecimal.TEN, d1, Integer.MAX_VALUE));
        v.lanca("Receita inválida não é gravada", ValidacaoException.class,
                () -> app.receitas().cadastrar("X", new BigDecimal("-5"), d1, "Y"));

        ResumoFinanceiro depois = app.relatorios().resumo();
        v.igualNumero("Total de receitas aumenta 2600.50", "2600.50",
                depois.totalReceitas().subtract(antes.totalReceitas()));
        v.igualNumero("Total de despesas aumenta 50.25", "50.25",
                depois.totalDespesas().subtract(antes.totalDespesas()));
        v.igualNumero("Saldo varia 2550.25", "2550.25", depois.saldo().subtract(antes.saldo()));

        List<Lancamento> todos = app.relatorios().listarLancamentos();
        v.igual("Relatório lista 4 lançamentos novos", lancamentosAntes + 4, todos.size());

        List<Lancamento> ultimos = app.relatorios().ultimosLancamentos(3);
        v.igual("Dashboard limita a 3 lançamentos", 3, ultimos.size());
        v.verdadeiro("Lançamentos vêm do mais recente para o mais antigo",
                !ultimos.get(0).getData().isBefore(ultimos.get(1).getData())
                && !ultimos.get(1).getData().isBefore(ultimos.get(2).getData()));
        v.igual("Mais recente tem a data 12/01/2031", d3, ultimos.get(0).getData());
        v.igual("Despesa lida mantém a categoria", cat.getNome(),
                ultimos.stream().filter(l -> l.getTipo() == TipoLancamento.DESPESA)
                        .findFirst().orElseThrow().getDetalhe());
    }

    public void testarSaldoComecandoDoZero() {
        v.titulo("Saldo com aplicação limpa (somente memória)");
        Aplicacao app = Aplicacao.emMemoria();
        v.igualNumero("Saldo inicial é zero", "0", app.relatorios().resumo().saldo());
        Categoria c = app.categorias().cadastrar("Alimentacao");
        app.receitas().cadastrar("Salario", new BigDecimal("2500.00"), LocalDate.now(), "Empresa XYZ");
        app.despesas().cadastrar("Almoco", new BigDecimal("35.00"), LocalDate.now(), c.getId());
        v.igualNumero("Saldo = 2500 - 35 = 2465", "2465.00", app.relatorios().resumo().saldo());
        v.igual("Formatado para exibição", "R$ 2.465,00",
                FormatadorMoeda.formatar(app.relatorios().resumo().saldo()).replace(' ', ' '));
    }
}

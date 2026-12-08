# MinhaGranaTestes — projeto de testes JUnit (etapa 7)

Projeto NetBeans com os testes unitários do núcleo do MinhaGrana (pasta pai).
Não usa banco de dados: os serviços são testados com os repositórios em memória.

## Como executar

**NetBeans:** File → Open Project → escolha esta pasta (`MinhaGranaTestes`) →
botão direito no projeto → **Test** (Alt+F6).

**Linha de comando** (dentro desta pasta, com Ant instalado):

```bash
ant test
```

Antes de compilar os testes, o projeto compila automaticamente o núcleo
(`../build.xml`, alvo `compile`), então não é preciso abrir o outro projeto.

## Conteúdo

| Pacote de teste | Classes | Testes |
|---|---|---|
| `minhagrana.modelo` | `LancamentoTest`, `CategoriaTest` | 17 |
| `minhagrana.servico` | `CategoriaServicoTest`, `LancamentoServicosTest`, `RelatorioServicoTest`, `ResumoFinanceiroTest` | 33 |
| `minhagrana.util` | `ConversorEntradaTest`, `ConversorEntradaValorTest`, `FormatadorMoedaTest` | 21 |
| **Total** | | **71** |

Bibliotecas (pasta `lib`): JUnit 4.13.2 e Hamcrest 2.2.

O plano de testes completo está em `../docs/Plano_de_Testes_MinhaGrana.docx`.

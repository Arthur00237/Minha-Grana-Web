# MinhaGrana — núcleo refatorado (preparado para a versão web)

Etapa 6 do PI: o sistema desktop (Java Swing) foi refatorado para separar as
**regras de negócio** da **interface**. Este projeto NetBeans não contém nenhuma
classe Swing e pode ser reutilizado por servlets, Spring, JSP etc.

## Estrutura

```
src/minhagrana/
├── modelo/        Lancamento (abstrata), Receita, Despesa, Categoria, TipoLancamento
├── excecao/       ValidacaoException, RepositorioException
├── repositorio/   Interfaces (CategoriaRepositorio, ReceitaRepositorio, DespesaRepositorio)
│   ├── jdbc/      Implementações MySQL + ConfiguracaoBanco + FabricaConexao
│   └── memoria/   Implementações em memória (testes)
├── servico/       CategoriaServico, ReceitaServico, DespesaServico, RelatorioServico, ResumoFinanceiro
├── util/          ConversorEntrada, FormatadorMoeda
├── app/           Aplicacao (composição/injeção) e Main (executa os testes)
└── teste/         Verificador e SuiteDeTestes (chamados pelo main)
banco/schema.sql   Script do banco (tabelas categorias, receitas, despesas)
```

## Como executar

1. Abra a pasta no NetBeans (File → Open Project) e use **Run (F6)**.
   O `main()` roda 47 testes com repositórios em memória — não precisa de banco.
2. Para repetir os testes no MySQL:
   - execute `banco/schema.sql` no MySQL Workbench;
   - copie `banco.properties.exemplo` para `banco.properties` e informe usuário/senha
     (ou use as variáveis `MINHAGRANA_DB_URL`, `MINHAGRANA_DB_USER`, `MINHAGRANA_DB_PASSWORD`);
   - em *Project Properties → Run → Arguments* coloque `--banco`.
   Atenção: esse modo grava registros de teste no banco.

Por linha de comando:

```bash
javac -encoding UTF-8 -d build/classes $(find src -name '*.java')
java -cp build/classes:lib/mysql-connector-j-9.6.0.jar minhagrana.app.Main [--banco]
```

Requisitos: Java 21+.

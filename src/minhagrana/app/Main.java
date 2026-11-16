package minhagrana.app;

import minhagrana.excecao.RepositorioException;
import minhagrana.repositorio.jdbc.ConfiguracaoBanco;
import minhagrana.teste.SuiteDeTestes;
import minhagrana.teste.Verificador;

/**
 * Ponto de entrada do projeto refatorado. Como a camada de apresentação
 * (Swing) foi removida, o main() executa os testes que comprovam que as
 * regras de negócio funcionam sem nenhuma interface.
 *
 * Uso:
 *   (sem argumentos)  testes com repositórios em memória
 *   --banco           além disso, repete os testes no MySQL configurado
 *                     (atenção: grava registros de teste no banco)
 */
public class Main {

    public static void main(String[] args) {
        boolean comBanco = args.length > 0 && "--banco".equals(args[0]);

        Verificador verificador = new Verificador();
        SuiteDeTestes suite = new SuiteDeTestes(verificador);

        suite.testarDominio();
        suite.testarUtilitarios();
        suite.testarSaldoComecandoDoZero();

        Aplicacao memoria = Aplicacao.emMemoria();
        suite.testarCategorias(memoria, "memória");
        suite.testarLancamentosERelatorio(memoria, "memória");

        if (comBanco) {
            try {
                Aplicacao banco = Aplicacao.comBanco(ConfiguracaoBanco.carregar());
                banco.categorias().listar(); // falha cedo se não conectar
                suite.testarCategorias(banco, "MySQL");
                suite.testarLancamentosERelatorio(banco, "MySQL");
            } catch (RepositorioException e) {
                System.out.println();
                System.out.println("[FALHA] Não foi possível testar o MySQL: " + e.getMessage());
                verificador.verdadeiro("Conexão com o MySQL", false);
            }
        } else {
            System.out.println();
            System.out.println("(Testes com MySQL ignorados. Rode com o argumento --banco para incluí-los.)");
        }

        System.out.println();
        System.out.println("==========================================");
        System.out.printf("Testes: %d | Passaram: %d | Falharam: %d%n",
                verificador.getTotal(), verificador.getTotal() - verificador.getFalhas(),
                verificador.getFalhas());
        System.out.println(verificador.passou() ? "RESULTADO: TUDO OK" : "RESULTADO: HÁ FALHAS");
        System.exit(verificador.passou() ? 0 : 1);
    }
}

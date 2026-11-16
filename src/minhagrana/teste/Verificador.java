package minhagrana.teste;

/**
 * Mini-framework de testes para ser usado a partir do main()
 * (o enunciado pede testes no main, sem depender de JUnit).
 */
public class Verificador {

    /** Bloco de código que deve lançar uma exceção. */
    public interface Acao {
        void executar() throws Exception;
    }

    private int total;
    private int falhas;

    public void verdadeiro(String descricao, boolean condicao) {
        total++;
        if (condicao) {
            System.out.println("  [OK]    " + descricao);
        } else {
            falhas++;
            System.out.println("  [FALHA] " + descricao);
        }
    }

    public void igual(String descricao, Object esperado, Object obtido) {
        boolean ok = esperado == null ? obtido == null : esperado.equals(obtido);
        verdadeiro(ok ? descricao : descricao + " (esperado=" + esperado + ", obtido=" + obtido + ")", ok);
    }

    /** Compara BigDecimal pelo valor numérico, ignorando a escala (10 == 10.00). */
    public void igualNumero(String descricao, String esperado, java.math.BigDecimal obtido) {
        boolean ok = obtido != null && new java.math.BigDecimal(esperado).compareTo(obtido) == 0;
        verdadeiro(ok ? descricao : descricao + " (esperado=" + esperado + ", obtido=" + obtido + ")", ok);
    }

    /** Verifica que a ação lança exceção do tipo informado. */
    public void lanca(String descricao, Class<? extends Throwable> tipo, Acao acao) {
        try {
            acao.executar();
            verdadeiro(descricao + " (nenhuma exceção lançada)", false);
        } catch (Throwable t) {
            verdadeiro(descricao + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage(),
                    tipo.isInstance(t));
        }
    }

    public void titulo(String texto) {
        System.out.println();
        System.out.println("== " + texto);
    }

    public int getTotal() {
        return total;
    }

    public int getFalhas() {
        return falhas;
    }

    public boolean passou() {
        return falhas == 0;
    }
}

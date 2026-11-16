package minhagrana.servico;

import java.math.BigDecimal;

/**
 * Totais financeiros calculados uma única vez em {@link RelatorioServico}
 * (antes o cálculo estava duplicado em quatro lugares).
 */
public record ResumoFinanceiro(BigDecimal totalReceitas, BigDecimal totalDespesas) {

    public BigDecimal saldo() {
        return totalReceitas.subtract(totalDespesas);
    }
}

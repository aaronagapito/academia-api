package br.com.aaron.academia.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Cálculo de percentuais usado pelos relatórios.
 */
public final class Percentual {

    private static final BigDecimal CEM = new BigDecimal("100");

    private Percentual() {
    }

    /**
     * Quanto "parte" representa de "total", em percentual com uma casa decimal.
     * Ex.: de(15, 60) = 25.0
     * Se o total for zero (ou negativo), devolve 0.0, para não dividir por zero.
     */
    public static BigDecimal de(BigDecimal parte, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return parte.multiply(CEM).divide(total, 1, RoundingMode.HALF_UP);
    }

    public static BigDecimal de(long parte, long total) {
        return de(BigDecimal.valueOf(parte), BigDecimal.valueOf(total));
    }
}

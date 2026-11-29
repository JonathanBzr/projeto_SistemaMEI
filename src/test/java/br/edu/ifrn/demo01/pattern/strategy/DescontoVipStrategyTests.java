package br.edu.ifrn.demo01.pattern.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DescontoVipStrategyTests {

    private final DescontoVipStrategy descontoVipStrategy = new DescontoVipStrategy();
    private final SemDescontoStrategy semDescontoStrategy = new SemDescontoStrategy();

    @Test
    void descontoVipSoAplicaAcimaDeCem() {
        assertEquals(BigDecimal.ZERO, descontoVipStrategy.calcularDesconto(new BigDecimal("100.00")));
        assertEquals(new BigDecimal("15.00"),
                descontoVipStrategy.calcularDesconto(new BigDecimal("150.00")));
    }

    @Test
    void semDescontoSempreRetornaZero() {
        assertEquals(BigDecimal.ZERO, semDescontoStrategy.calcularDesconto(new BigDecimal("150.00")));
    }
}

package br.edu.ifrn.demo01.pattern.strategy;

import java.math.BigDecimal;

/**
 * Contrato do padrão Strategy para cálculo de descontos.
 * Permite trocar a política de desconto sem encadear condicionais if/else no serviço de venda.
 */
public interface DescontoStrategy {

    /** Calcula o desconto aplicável ao valor total informado. */
    BigDecimal calcularDesconto(BigDecimal valorTotal);
}

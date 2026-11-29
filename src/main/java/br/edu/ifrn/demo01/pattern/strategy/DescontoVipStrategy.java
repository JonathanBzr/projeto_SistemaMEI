package br.edu.ifrn.demo01.pattern.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Estratégia de desconto VIP: aplica 10% para valores acima de R$ 100,00.
 * A política é isolada nesta implementação em vez de compor condicionais no serviço.
 */
@Component
public class DescontoVipStrategy implements DescontoStrategy {

    private static final BigDecimal VALOR_MINIMO = new BigDecimal("100");
    private static final BigDecimal PERCENTUAL_DESCONTO = new BigDecimal("0.10");

    @Override
    public BigDecimal calcularDesconto(BigDecimal valorTotal) {
        // A regra de elegibilidade pertence à estratégia e evita if/else no fluxo da venda.
        if (valorTotal.compareTo(VALOR_MINIMO) <= 0) {
            return BigDecimal.ZERO;
        }

        return valorTotal.multiply(PERCENTUAL_DESCONTO).setScale(2, RoundingMode.HALF_UP);
    }
}

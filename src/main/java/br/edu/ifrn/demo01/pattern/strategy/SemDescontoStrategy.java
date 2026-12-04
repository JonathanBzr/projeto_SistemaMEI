package br.edu.ifrn.demo01.pattern.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Estratégia alternativa sem desconto. O serviço pode selecionar outra política
 * sem adicionar ramificações if/else ao cálculo da venda.
 */
@Component
public class SemDescontoStrategy implements DescontoStrategy {

    @Override
    public BigDecimal calcularDesconto(BigDecimal valorTotal) {
        return BigDecimal.ZERO;
    }
}

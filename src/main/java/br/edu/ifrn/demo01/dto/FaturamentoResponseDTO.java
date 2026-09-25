package br.edu.ifrn.demo01.dto;

import java.math.BigDecimal;

public record FaturamentoResponseDTO(
    Integer ano,
    Integer mes,
    BigDecimal faturamentoTotal,
    Long quantidadeVendas,
    BigDecimal ticketMedio,
    BigDecimal limiteAnualMEI,
    BigDecimal percentualAtingidoMEI
) {}
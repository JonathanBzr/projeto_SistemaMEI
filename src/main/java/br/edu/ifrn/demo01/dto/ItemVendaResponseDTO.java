package br.edu.ifrn.demo01.dto;

import java.math.BigDecimal;

public record ItemVendaResponseDTO(
    Long itemId,
    String nomeItem,
    Integer quantidade,
    BigDecimal precoVendido,
    BigDecimal subTotal
) {}
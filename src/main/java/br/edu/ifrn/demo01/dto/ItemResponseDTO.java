package br.edu.ifrn.demo01.dto;

import java.math.BigDecimal;

public record ItemResponseDTO(
    Long id,
    String nome,
    String sku,
    BigDecimal precoVenda,
    BigDecimal custo,
    Integer qtdEstoque,
    Boolean ativo
) {}
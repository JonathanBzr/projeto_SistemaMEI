package br.edu.ifrn.demo01.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaResponseDTO(
    Long id,
    Long clienteId,
    String nomeCliente,
    LocalDateTime dataHora,
    BigDecimal valorTotal,
    BigDecimal desconto,
    BigDecimal valorTotalComDesconto,
    String status,
    String formaPagamento,
    List<ItemVendaResponseDTO> itens
) {}
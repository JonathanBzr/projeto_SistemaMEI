package br.edu.ifrn.demo01.dto;

import br.edu.ifrn.demo01.model.Venda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaResponseDTO(
    Long id,
    Long clienteId,
    String nomeCliente,
    LocalDateTime dataHora,
    BigDecimal valorTotal,
    String status,
    List<ItemVendaResponseDTO> itens
) {
    public VendaResponseDTO(Venda venda) {
        this(
            venda.getId(),
            venda.getCliente() != null ? venda.getCliente().getId() : null,
            venda.getCliente() != null ? venda.getCliente().getNome() : "Cliente não identificado",
            venda.getDataHora(),
            venda.getValorTotal(),
            venda.getStatus() != null ? venda.getStatus().toString() : "REALIZADA",
            venda.getItens() != null ? venda.getItens().stream().map(ItemVendaResponseDTO::new).toList() : List.of()
        );
    }
}
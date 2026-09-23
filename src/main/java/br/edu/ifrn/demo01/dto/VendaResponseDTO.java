package br.edu.ifrn.demo01.dto;

import br.edu.ifrn.demo01.model.Venda;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaResponseDTO(
    Long id,
    LocalDateTime dataHora,
    BigDecimal valorTotal,
    String status,
    List<ItemVendaResponseDTO> itens
) {
    public VendaResponseDTO(Venda venda) {
        this(
            venda.getId(),
            venda.getDataHora(),
            venda.getValorTotal(),
            venda.getStatus(),
            venda.getItens().stream().map(ItemVendaResponseDTO::new).toList()
        );
    }
}
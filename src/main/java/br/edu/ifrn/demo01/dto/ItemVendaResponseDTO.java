package br.edu.ifrn.demo01.dto;

import br.edu.ifrn.demo01.model.ItemVenda;
import java.math.BigDecimal;

public record ItemVendaResponseDTO(
    Long itemId,
    String nomeItem,
    Integer quantidade,
    BigDecimal precoVendido,
    BigDecimal subTotal
) {
    public ItemVendaResponseDTO(ItemVenda iv) {
        this(
            iv.getItem().getId(),
            iv.getItem().getNome(),
            iv.getQuantidade(),
            iv.getPrecoVendido(),
            iv.getSubTotal()
        );
    }
}
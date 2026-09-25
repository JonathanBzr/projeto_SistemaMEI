package br.edu.ifrn.demo01.dto;

import br.edu.ifrn.demo01.model.Item;

import java.math.BigDecimal;

public record ItemResponseDTO(
    Long id,
    String nome,
    String sku,
    BigDecimal precoVenda,
    BigDecimal custo,
    Integer qtdEstoque,
    Boolean ativo
) {
    public ItemResponseDTO(Item item) {
        this(
            item.getId(),
            item.getNome(),
            item.getSku(),
            item.getPrecoVenda(),
            item.getCusto(),
            item.getQtdEstoque(),
            item.getAtivo()
        );
    }
}
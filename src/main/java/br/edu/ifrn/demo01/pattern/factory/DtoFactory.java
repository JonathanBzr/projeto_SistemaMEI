package br.edu.ifrn.demo01.pattern.factory;

import br.edu.ifrn.demo01.dto.ClienteResponseDTO;
import br.edu.ifrn.demo01.dto.ItemResponseDTO;
import br.edu.ifrn.demo01.dto.ItemVendaResponseDTO;
import br.edu.ifrn.demo01.dto.VendaResponseDTO;
import br.edu.ifrn.demo01.model.Cliente;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.ItemVenda;
import br.edu.ifrn.demo01.model.Venda;

import java.math.BigDecimal;
import java.util.List;

/**
 * Factory que centraliza a criação dos DTOs de resposta a partir das entidades,
 * mantendo a conversão fora dos controllers. Os DTOs também evitam expor relações
 * JPA bidirecionais que poderiam causar recursão infinita na serialização JSON.
 */
public final class DtoFactory {

    private DtoFactory() {
    }

    public static ClienteResponseDTO criarClienteResponse(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpfCnpj(),
                cliente.getTelefone(),
                cliente.getEmail()
        );
    }

    /**
     * Omite o custo para quem não tem permissão, reduzindo o risco de divulgação
     * indevida (Information Disclosure) dos dados comerciais.
     */
    public static ItemResponseDTO criarItemResponse(Item item, boolean podeVerCusto) {
        return new ItemResponseDTO(
                item.getId(),
                item.getNome(),
                item.getSku(),
                item.getPrecoVenda(),
                podeVerCusto ? item.getCusto() : null,
                item.getQtdEstoque(),
                item.getAtivo()
        );
    }

    public static ItemVendaResponseDTO criarItemVendaResponse(ItemVenda itemVenda) {
        return new ItemVendaResponseDTO(
                itemVenda.getItem().getId(),
                itemVenda.getItem().getNome(),
                itemVenda.getQuantidade(),
                itemVenda.getPrecoVendido(),
                itemVenda.getSubTotal()
        );
    }

    public static VendaResponseDTO criarVendaResponse(Venda venda) {
        BigDecimal desconto = venda.getDesconto() != null ? venda.getDesconto() : BigDecimal.ZERO;
        BigDecimal valorTotalComDesconto = venda.getValorTotal() != null
                ? venda.getValorTotal()
                : BigDecimal.ZERO;
        BigDecimal valorTotal = valorTotalComDesconto.add(desconto);
        List<ItemVendaResponseDTO> itens = venda.getItens() != null
                ? venda.getItens().stream().map(DtoFactory::criarItemVendaResponse).toList()
                : List.of();

        return new VendaResponseDTO(
                venda.getId(),
                venda.getCliente() != null ? venda.getCliente().getId() : null,
                venda.getCliente() != null ? venda.getCliente().getNome() : "Cliente não identificado",
                venda.getDataHora(),
                valorTotal,
                desconto,
                valorTotalComDesconto,
                venda.getStatus() != null ? venda.getStatus().toString() : "REALIZADA",
                venda.getFormaPagamento() != null ? venda.getFormaPagamento() : "NAO_INFORMADO",
                itens
        );
    }
}

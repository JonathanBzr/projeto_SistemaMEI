package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.ItemVenda;
import br.edu.ifrn.demo01.model.Venda;
import br.edu.ifrn.demo01.repository.ItemRepository;
import br.edu.ifrn.demo01.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Transactional
    public Venda registrarVenda(Venda venda) {
        double valorTotal = 0.0;

        for (ItemVenda iv : venda.getItens()) {
            // Busca o item no banco
            Item item = itemRepository.findById(iv.getItem().getId())
                    .orElseThrow(() -> new RuntimeException("Item não encontrado"));

            // Abate do estoque (valida se tem saldo)
            item.abaterEstoque(iv.getQuantidade());
            itemRepository.save(item);

            // Preenche histórico financeiro da venda
            iv.setPrecoVendido(item.getPrecoVenda());
            iv.setCustoNoMomentoDaVenda(item.getCusto());
            iv.setSubTotal(item.getPrecoVenda() * iv.getQuantidade());
            iv.setVenda(venda);

            valorTotal += iv.getSubTotal();
        }

        venda.setValorTotal(valorTotal);
        return vendaRepository.save(venda);
    }

    @Transactional
    public Venda cancelarVenda(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));

        if ("CANCELADA".equals(venda.getStatus())) {
            throw new RuntimeException("Venda já está cancelada");
        }

        // Devolve o estoque
        for (ItemVenda iv : venda.getItens()) {
            Item item = iv.getItem();
            item.devolverEstoque(iv.getQuantidade());
            itemRepository.save(item);
        }

        venda.setStatus("CANCELADA");
        return vendaRepository.save(venda);
    }
}
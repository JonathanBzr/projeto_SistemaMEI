package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ItemVendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.ItemVenda;
import br.edu.ifrn.demo01.model.Venda;
import br.edu.ifrn.demo01.repository.ItemRepository;
import br.edu.ifrn.demo01.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Transactional
    public VendaResponseDTO registrarVenda(VendaRequestDTO dto) {
        Venda venda = new Venda();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemVendaRequestDTO itemDto : dto.itens()) {
            Item item = itemRepository.findById(itemDto.itemId())
                    .orElseThrow(() -> new RegraNegocioException("Item com ID " + itemDto.itemId() + " não encontrado"));

            // Validação do estoque antes de tentar abater
            if (item.getQtdEstoque() < itemDto.quantidade()) {
                throw new RegraNegocioException("Estoque insuficiente para o item '" + item.getNome() + "'. Disponível: " + item.getQtdEstoque());
            }

            item.abaterEstoque(itemDto.quantidade());
            itemRepository.save(item);

            ItemVenda iv = new ItemVenda();
            iv.setItem(item);
            iv.setQuantidade(itemDto.quantidade());
            iv.setPrecoVendido(item.getPrecoVenda());
            iv.setCustoNoMomentoDaVenda(item.getCusto());

            BigDecimal subTotal = item.getPrecoVenda().multiply(BigDecimal.valueOf(itemDto.quantidade()));
            iv.setSubTotal(subTotal);
            iv.setVenda(venda);

            venda.getItens().add(iv);
            valorTotal = valorTotal.add(subTotal);
        }

        venda.setValorTotal(valorTotal);
        venda.setStatus("REALIZADA");

        Venda vendaSalva = vendaRepository.save(venda);
        return new VendaResponseDTO(vendaSalva);
    }

    @Transactional
    public VendaResponseDTO cancelarVenda(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Venda não encontrada com ID: " + id));

        if ("CANCELADA".equals(venda.getStatus())) {
            throw new RegraNegocioException("Venda já está cancelada");
        }

        for (ItemVenda iv : venda.getItens()) {
            Item item = iv.getItem();
            item.devolverEstoque(iv.getQuantidade());
            itemRepository.save(item);
        }

        venda.setStatus("CANCELADA");
        Venda vendaSalva = vendaRepository.save(venda);
        return new VendaResponseDTO(vendaSalva);
    }

    public List<VendaResponseDTO> listarTodas() {
        return vendaRepository.findAll()
                .stream()
                .map(VendaResponseDTO::new)
                .toList();
    }
}
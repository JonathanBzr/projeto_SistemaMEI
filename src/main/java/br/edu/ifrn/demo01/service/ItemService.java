package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ItemRequestDTO;
import br.edu.ifrn.demo01.dto.ItemResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ItemResponseDTO cadastrar(ItemRequestDTO dto) {
        if (itemRepository.existsBySku(dto.sku())) {
            throw new RegraNegocioException("Já existe um item cadastrado com o SKU: " + dto.sku());
        }

        Item item = new Item();
        item.setNome(dto.nome());
        item.setSku(dto.sku());
        item.setPrecoVenda(dto.precoVenda());
        item.setCusto(dto.custo());
        item.setQtdEstoque(dto.qtdEstoque());
        item.setAtivo(true);

        item = itemRepository.save(item);
        return new ItemResponseDTO(item);
    }

    public List<ItemResponseDTO> listarTodos() {
        return itemRepository.findByAtivoTrue()
                .stream()
                .map(ItemResponseDTO::new)
                .toList();
    }

    public ItemResponseDTO buscarPorId(Long id) {
        Item item = itemRepository.findById(id)
                .filter(Item::getAtivo)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado ou inativo com ID: " + id));
        return new ItemResponseDTO(item);
    }

    @Transactional
    public ItemResponseDTO atualizar(Long id, ItemRequestDTO dto) {
        Item item = itemRepository.findById(id)
                .filter(Item::getAtivo)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado ou inativo com ID: " + id));

        if (!item.getSku().equals(dto.sku()) && itemRepository.existsBySku(dto.sku())) {
            throw new RegraNegocioException("Já existe um item cadastrado com o SKU: " + dto.sku());
        }

        item.setNome(dto.nome());
        item.setSku(dto.sku());
        item.setPrecoVenda(dto.precoVenda());
        item.setCusto(dto.custo());
        item.setQtdEstoque(dto.qtdEstoque());

        item = itemRepository.save(item);
        return new ItemResponseDTO(item);
    }

    @Transactional
    public void desativar(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado com ID: " + id));

        item.setAtivo(false);
        itemRepository.save(item);
    }
}
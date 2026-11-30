package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ItemRequestDTO;
import br.edu.ifrn.demo01.dto.ItemResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.pattern.factory.DtoFactory;
import br.edu.ifrn.demo01.repository.ItemRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Camada de regra de negócio de itens, independente do protocolo HTTP.
 * Coordena a persistência e aplica regras de cadastro, atualização e disponibilidade.
 * Os métodos transacionais agrupam alterações para que sejam confirmadas ou revertidas
 * em conjunto quando ocorre uma falha.
 */
@Slf4j
@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ItemResponseDTO cadastrar(ItemRequestDTO dto) {
        log.info("[SERVICE] Iniciando cadastro de item");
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
        return DtoFactory.criarItemResponse(item, true);
    }

    /**
     * Retorna uma página em vez de carregar o catálogo inteiro, limitando memória e tráfego
     * conforme o tamanho solicitado.
     */
    public Page<ItemResponseDTO> listarTodos(int page, int size, boolean podeVerCusto) {
        log.info("[SERVICE] Listando itens ativos");
        return itemRepository.findByAtivoTrue(PageRequest.of(page, size, Sort.by("id").descending()))
                .map(item -> DtoFactory.criarItemResponse(item, podeVerCusto));
    }

    public ItemResponseDTO buscarPorId(Long id, boolean podeVerCusto) {
        log.info("[SERVICE] Buscando item por identificador");
        Item item = itemRepository.findById(id)
                .filter(Item::getAtivo)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado ou inativo com ID: " + id));
        return DtoFactory.criarItemResponse(item, podeVerCusto);
    }

    /**
     * Centraliza a validação e a baixa de estoque no serviço de itens (SRP);
     * VendaService delega esta operação em vez de duplicar sua regra.
     */
    @Transactional
    public void abaterEstoque(Long itemId, Integer quantidade) {
        Item item = itemRepository.findById(itemId)
                .filter(Item::getAtivo)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado"));

        if (item.getQtdEstoque() < quantidade) {
            throw new RegraNegocioException("Estoque insuficiente para o item: " + item.getNome());
        }

        item.setQtdEstoque(item.getQtdEstoque() - quantidade);
        itemRepository.save(item);
    }

    @Transactional
    public ItemResponseDTO atualizar(Long id, ItemRequestDTO dto) {
        log.info("[SERVICE] Iniciando atualização de item");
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
        return DtoFactory.criarItemResponse(item, true);
    }

    @Transactional
    public void desativar(Long id) {
        log.info("[SERVICE] Iniciando desativação de item");
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Item não encontrado com ID: " + id));

        item.setAtivo(false);
        itemRepository.save(item);
    }
}
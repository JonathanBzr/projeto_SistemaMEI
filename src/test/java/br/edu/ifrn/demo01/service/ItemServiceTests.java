package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ItemRequestDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTests {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemService itemService;

    @Test
    void cadastrarRejeitaSkuJaExistente() {
        ItemRequestDTO dto = itemRequest("SKU-EXISTENTE");
        when(itemRepository.existsBySku(dto.sku())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> itemService.cadastrar(dto));
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void atualizarPermiteManterSkuDoProprioItem() {
        Item item = itemExistente("SKU-ATUAL");
        ItemRequestDTO dto = itemRequest("SKU-ATUAL");
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);

        itemService.atualizar(1L, dto);

        verify(itemRepository, never()).existsBySku(dto.sku());
        verify(itemRepository).save(item);
        assertEquals(dto.sku(), item.getSku());
    }

    @Test
    void atualizarRejeitaSkuDeOutroItem() {
        Item item = itemExistente("SKU-ATUAL");
        ItemRequestDTO dto = itemRequest("SKU-OUTRO");
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.existsBySku(dto.sku())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> itemService.atualizar(1L, dto));
        verify(itemRepository, never()).save(any(Item.class));
    }

    private Item itemExistente(String sku) {
        Item item = new Item();
        item.setId(1L);
        item.setNome("Item existente");
        item.setSku(sku);
        item.setPrecoVenda(new BigDecimal("10.00"));
        item.setCusto(new BigDecimal("5.00"));
        item.setQtdEstoque(3);
        item.setAtivo(true);
        return item;
    }

    private ItemRequestDTO itemRequest(String sku) {
        return new ItemRequestDTO(
                "Item atualizado",
                sku,
                new BigDecimal("12.00"),
                new BigDecimal("6.00"),
                4
        );
    }
}

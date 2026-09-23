package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.dto.ItemRequestDTO;
import br.edu.ifrn.demo01.dto.ItemResponseDTO;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.repository.ItemRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/itens")
public class ItemController {

    @Autowired
    private ItemRepository itemRepository;

    @PostMapping
    public ResponseEntity<ItemResponseDTO> cadastrar(@Valid @RequestBody ItemRequestDTO dto) {
        Item item = new Item();
        item.setNome(dto.nome());
        item.setSku(dto.sku());
        item.setPrecoVenda(dto.precoVenda());
        item.setCusto(dto.custo());
        item.setQtdEstoque(dto.qtdEstoque());

        Item itemSalvo = itemRepository.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ItemResponseDTO(itemSalvo));
    }

    @GetMapping
    public ResponseEntity<List<ItemResponseDTO>> listarTodos() {
        List<ItemResponseDTO> lista = itemRepository.findAll()
                .stream()
                .map(ItemResponseDTO::new)
                .toList();
        return ResponseEntity.ok(lista);
    }
}
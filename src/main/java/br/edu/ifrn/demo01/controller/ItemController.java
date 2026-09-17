package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.repository.ItemRepository;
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

    // Rota para cadastrar um novo produto
    @PostMapping
    public ResponseEntity<Item> cadastrar(@RequestBody Item item) {
        Item novoItem = itemRepository.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoItem);
    }

    // Rota para listar todos os produtos
    @GetMapping
    public ResponseEntity<List<Item>> listarTodos() {
        return ResponseEntity.ok(itemRepository.findAll());
    }
}
package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.dto.ItemRequestDTO;
import br.edu.ifrn.demo01.dto.ItemResponseDTO;
import br.edu.ifrn.demo01.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/itens")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<ItemResponseDTO> cadastrar(@Valid @RequestBody ItemRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.cadastrar(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<List<ItemResponseDTO>> listarTodos() {
        return ResponseEntity.ok(itemService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<ItemResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<ItemResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ItemRequestDTO dto) {
        return ResponseEntity.ok(itemService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        itemService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
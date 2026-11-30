package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.dto.ItemRequestDTO;
import br.edu.ifrn.demo01.dto.ItemResponseDTO;
import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

/**
 * Camada de apresentação: recebe requisições HTTP de itens, delega ao service
 * e devolve as respostas. Não contém regras de negócio.
 * @RestController serializa os retornos como JSON e @RequestMapping define o prefixo das rotas.
 */
@Slf4j
@RestController
@RequestMapping("/api/itens")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // POST /api/itens -> cadastra um item e responde 201 (Created).
    // @RequestBody converte o JSON em ItemRequestDTO; @Valid valida seus campos.
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<ItemResponseDTO> cadastrar(@Valid @RequestBody ItemRequestDTO dto) {
        log.info("[CONTROLLER] Requisição recebida: POST /api/itens");
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.cadastrar(dto));
    }

    // page é baseado em zero e size limita os itens retornados (padrão: 10).
    // O principal fornece o perfil usado para ocultar o custo de quem não é MEI.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<Page<ItemResponseDTO>> listarTodos(
            @AuthenticationPrincipal Usuario usuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/itens");
        boolean podeVerCusto = usuario.getRole() == Role.ROLE_MEI;
        return ResponseEntity.ok(itemService.listarTodos(page, size, podeVerCusto));
    }

    // O principal informa o perfil ao service para aplicar a mesma regra de visibilidade do custo.
    // GET /api/itens/{id} -> consulta um item e responde 200 (OK).
    // @PathVariable vincula o segmento {id} da URL ao parâmetro id.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<ItemResponseDTO> buscarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/itens/{}", id);
        boolean podeVerCusto = usuario.getRole() == Role.ROLE_MEI;
        return ResponseEntity.ok(itemService.buscarPorId(id, podeVerCusto));
    }

    // PUT /api/itens/{id} -> atualiza um item e responde 200 (OK).
    // @PathVariable identifica o item; @RequestBody converte o JSON em ItemRequestDTO.
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<ItemResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ItemRequestDTO dto) {
        log.info("[CONTROLLER] Requisição recebida: PUT /api/itens/{}", id);
        return ResponseEntity.ok(itemService.atualizar(id, dto));
    }

    // DELETE /api/itens/{id} -> desativa o item e responde 204 (No Content).
    // @PathVariable vincula o segmento {id} da URL ao parâmetro id.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        log.info("[CONTROLLER] Requisição recebida: DELETE /api/itens/{}", id);
        itemService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
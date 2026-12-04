package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.dto.ClienteRequestDTO;
import br.edu.ifrn.demo01.dto.ClienteResponseDTO;
import br.edu.ifrn.demo01.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Camada de apresentação: recebe requisições HTTP de clientes, delega ao service
 * e devolve as respostas. Não contém regras de negócio.
 * @RestController serializa os retornos como JSON e @RequestMapping define o prefixo das rotas.
 */
@Slf4j
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // POST /api/clientes -> cadastra um cliente e responde 201 (Created).
    // @RequestBody converte o JSON em ClienteRequestDTO; @Valid valida seus campos.
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<ClienteResponseDTO> criar(@Valid @RequestBody ClienteRequestDTO dto) {
        log.info("[CONTROLLER] Requisição recebida: POST /api/clientes");
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(dto));
    }

    // GET /api/clientes -> lista clientes e responde 200 (OK).
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<List<ClienteResponseDTO>> listarTodos() {
        log.info("[CONTROLLER] Requisição recebida: GET /api/clientes");
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    // GET /api/clientes/{id} -> consulta um cliente e responde 200 (OK).
    // @PathVariable vincula o segmento {id} da URL ao parâmetro id.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<ClienteResponseDTO> buscarPorId(@PathVariable Long id) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/clientes/{}", id);
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }
}
package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.dto.FaturamentoResponseDTO;
import br.edu.ifrn.demo01.dto.VendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaResponseDTO;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.service.VendaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;

/**
 * Camada de apresentação: recebe requisições HTTP, delega as operações de venda
 * ao serviço e converte os resultados em respostas HTTP/JSON. Não contém regras de negócio.
 * @RestController serializa os retornos como JSON e @RequestMapping define o prefixo das rotas.
 */
@Slf4j
@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    // @AuthenticationPrincipal injeta o usuário autenticado; o service o associa como vendedor da venda.
    // POST /api/vendas -> cria uma venda e responde 201 (Created).
    // @RequestBody converte o JSON em VendaRequestDTO; @Valid aplica as validações do DTO.
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<VendaResponseDTO> registrarVenda(
            @Valid @RequestBody VendaRequestDTO dto,
            @AuthenticationPrincipal Usuario usuario) {
        log.info("[CONTROLLER] Requisição recebida: POST /api/vendas");
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaService.registrarVenda(dto, usuario));
    }

    // O principal identifica o vendedor cujas vendas serão consultadas pelo service.
    // page começa em 0; size limita a quantidade de resultados por página (padrão: 10).
    // GET /api/vendas/minhas -> lista as vendas do vendedor autenticado e responde 200 (OK).
    @GetMapping("/minhas")
    @PreAuthorize("hasAuthority('ROLE_VENDEDOR')")
    public ResponseEntity<Page<VendaResponseDTO>> listarMinhas(
            @AuthenticationPrincipal Usuario vendedor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/vendas/minhas");
        return ResponseEntity.ok(vendaService.listarPorVendedor(vendedor, page, size));
    }

    // page é baseado em zero e size define o limite da página para evitar listas enormes.
    // GET /api/vendas -> lista todas as vendas e responde 200 (OK).
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<Page<VendaResponseDTO>> listarTodas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/vendas");
        return ResponseEntity.ok(vendaService.listarTodas(page, size));
    }

    // PUT /api/vendas/{id}/cancelar -> cancela a venda identificada e responde 200 (OK).
    // @PathVariable vincula o segmento {id} da URL ao parâmetro id.
    @PutMapping("/{id}/cancelar")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<VendaResponseDTO> cancelarVenda(@PathVariable Long id) {
        log.info("[CONTROLLER] Requisição recebida: PUT /api/vendas/{}/cancelar", id);
        return ResponseEntity.ok(vendaService.cancelarVenda(id));
    }

    // GET /api/vendas/faturamento -> consulta o relatório anual ou mensal e responde 200 (OK).
    @GetMapping("/faturamento")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<FaturamentoResponseDTO> obterFaturamento(
            @RequestParam @Min(2000) @Max(2100) int ano,
            @RequestParam(required = false) @Min(1) @Max(12) Integer mes) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/vendas/faturamento");
        return ResponseEntity.ok(vendaService.obterRelatorioFaturamento(ano, mes));
    }

    // GET /api/vendas/{id}/recibo -> emite o recibo em texto e responde 200 (OK).
    // @PathVariable vincula o segmento {id} da URL ao parâmetro id.
    @GetMapping(value = "/{id}/recibo", produces = MediaType.TEXT_PLAIN_VALUE)
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<String> emitirRecibo(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        log.info("[CONTROLLER] Requisição recebida: GET /api/vendas/{}/recibo", id);
        // O service aplica autorização por objeto: vendedor só consulta vendas próprias.
        return ResponseEntity.ok(vendaService.gerarRecibo(id, usuario));
    }
}
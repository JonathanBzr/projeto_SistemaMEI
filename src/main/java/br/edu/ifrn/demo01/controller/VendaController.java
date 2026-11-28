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

import java.util.List;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<VendaResponseDTO> registrarVenda(
            @Valid @RequestBody VendaRequestDTO dto,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaService.registrarVenda(dto, usuario));
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasAuthority('ROLE_VENDEDOR')")
    public ResponseEntity<List<VendaResponseDTO>> listarMinhas(@AuthenticationPrincipal Usuario vendedor) {
        return ResponseEntity.ok(vendaService.listarPorVendedor(vendedor));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<List<VendaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(vendaService.listarTodas());
    }

    @PutMapping("/{id}/cancelar")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<VendaResponseDTO> cancelarVenda(@PathVariable Long id) {
        return ResponseEntity.ok(vendaService.cancelarVenda(id));
    }

    @GetMapping("/faturamento")
    @PreAuthorize("hasAuthority('ROLE_MEI')")
    public ResponseEntity<FaturamentoResponseDTO> obterFaturamento(
            @RequestParam @Min(2000) @Max(2100) int ano,
            @RequestParam(required = false) @Min(1) @Max(12) Integer mes) {
        return ResponseEntity.ok(vendaService.obterRelatorioFaturamento(ano, mes));
    }

    @GetMapping(value = "/{id}/recibo", produces = MediaType.TEXT_PLAIN_VALUE)
    @PreAuthorize("hasAnyAuthority('ROLE_MEI', 'ROLE_VENDEDOR')")
    public ResponseEntity<String> emitirRecibo(@PathVariable Long id) {
        return ResponseEntity.ok(vendaService.gerarRecibo(id));
    }
}
package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.model.Venda;
import br.edu.ifrn.demo01.service.VendaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    @Autowired
    private VendaService vendaService;

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Venda venda) {
        try {
            Venda novaVenda = vendaService.registrarVenda(venda);
            return ResponseEntity.status(HttpStatus.CREATED).body(novaVenda);
        } catch (RuntimeException e) {
            // Retorna 400 Bad Request em caso de falta de estoque, erro de validação, etc.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable Long id) {
        try {
            Venda vendaCancelada = vendaService.cancelarVenda(id);
            return ResponseEntity.ok(vendaCancelada);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
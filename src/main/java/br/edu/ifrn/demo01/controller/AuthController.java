package br.edu.ifrn.demo01.controller;

import br.edu.ifrn.demo01.dto.LoginRequestDTO;
import br.edu.ifrn.demo01.dto.OAuth2CodeExchangeRequest;
import br.edu.ifrn.demo01.dto.RegisterRequestDTO;
import br.edu.ifrn.demo01.dto.TokenResponseDTO;
import br.edu.ifrn.demo01.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

/**
 * Camada de apresentação: recebe requisições HTTP de autenticação, delega ao AuthService
 * e devolve a resposta. Não contém regras de negócio.
 * @RestController serializa os retornos como JSON e @RequestMapping define o prefixo das rotas.
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/registrar -> cria a conta e responde 201 (Created).
    // @RequestBody converte o JSON em RegisterRequestDTO; @Valid valida seus campos.
    @PostMapping("/registrar")
    public ResponseEntity<TokenResponseDTO> registrar(@Valid @RequestBody RegisterRequestDTO dto) {
        log.info("[CONTROLLER] Requisição recebida: POST /api/auth/registrar");
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    // POST /api/auth/login -> autentica e responde 200 (OK) com o token.
    // @RequestBody converte o JSON em LoginRequestDTO; não registrar credenciais em log.
    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        log.info("[CONTROLLER] Requisição recebida: POST /api/auth/login");
        return ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .body(authService.login(dto));
    }

    // O código OAuth2 é curto, opaco e de uso único; o JWT é entregue apenas no corpo da resposta.
    @PostMapping("/oauth2/exchange")
    public ResponseEntity<TokenResponseDTO> trocarCodigoOAuth2(
            @Valid @RequestBody OAuth2CodeExchangeRequest request
    ) {
        log.info("[CONTROLLER] Requisição recebida: POST /api/auth/oauth2/exchange");
        return ResponseEntity.ok()
                .cacheControl(org.springframework.http.CacheControl.noStore())
                .body(authService.trocarCodigoOAuth2(request.code()));
    }
}
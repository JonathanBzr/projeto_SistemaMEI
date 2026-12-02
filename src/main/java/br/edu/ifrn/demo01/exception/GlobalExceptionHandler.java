package br.edu.ifrn.demo01.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

/**
 * Tratamento transversal da camada HTTP: centraliza a conversão de erros em respostas
 * padronizadas. Violações de negócio, validação e JSON inválido retornam HTTP 400;
 * falhas inesperadas retornam HTTP 500 sem expor detalhes internos ao cliente.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Credenciais inválidas representam falha de autenticação e devem retornar 401.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResposta> tratarCredenciaisInvalidas(
            BadCredentialsException ex,
            HttpServletRequest request
    ) {
        log.warn("[CONTROLLER] Tentativa de autenticação rejeitada: {}", request.getRequestURI());
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.UNAUTHORIZED.value(),
            "Não autenticado",
            "Credenciais inválidas",
            null
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(erro);
    }

    // Trata erros de regras de negócio (ex: falta de stock)
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResposta> tratarRegraNegocio(RegraNegocioException ex, HttpServletRequest request) {
        log.warn("[CONTROLLER] Regra de negócio rejeitou a requisição: {}", request.getRequestURI());
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Regra de Negócio",
            ex.getMessage(),
            null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    // Trata erros de validação (@Valid nos DTOs)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.warn("[CONTROLLER] Falha de validação na requisição: {}", request.getRequestURI());
        List<ErroCampoDTO> erros = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(e -> new ErroCampoDTO(e.getField(), e.getDefaultMessage()))
            .toList();

        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Erro de Validação",
            "Um ou mais campos contêm valores inválidos",
            erros
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarJsonMalformado(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("[CONTROLLER] JSON inválido na requisição: {}", request.getRequestURI());
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "JSON inválido",
            "O corpo da requisição está ausente ou contém um JSON inválido",
            null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    /** Mantém o status 400 para validações executadas diretamente nos parâmetros do método. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResposta> tratarValidacaoDeMetodo(
            HandlerMethodValidationException ex,
            HttpServletRequest request) {
        log.warn("[CONTROLLER] Falha de validação de parâmetros: {}", request.getRequestURI());
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Erro de Validação",
            "Um ou mais parâmetros contêm valores inválidos",
            null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    /** Traduz falhas de autorização para HTTP 403 sem tratá-las como erros internos. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResposta> tratarAcessoNegado(
            AccessDeniedException ex,
            HttpServletRequest request) {
        log.warn("[CONTROLLER] Acesso não autorizado à rota: {}", request.getRequestURI());
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.FORBIDDEN.value(),
            "Acesso Negado",
            "O usuário não tem permissão para executar esta operação",
            null
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erro);
    }

    /** Converte falhas inesperadas em erro 500 padronizado, sem revelar detalhes internos. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarErroInterno(Exception ex, HttpServletRequest request) {
        log.error("[CONTROLLER] Erro interno ao processar requisição: {}", request.getRequestURI(), ex);
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Erro Interno",
            "Ocorreu um erro interno ao processar a requisição",
            null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
    }
}
package br.edu.ifrn.demo01.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Trata erros de regras de negócio (ex: falta de stock)
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResposta> tratarRegraNegocio(RegraNegocioException ex, HttpServletRequest request) {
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
        ErroResposta erro = new ErroResposta(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "JSON inválido",
            "O corpo da requisição está ausente ou contém um JSON inválido",
            null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}
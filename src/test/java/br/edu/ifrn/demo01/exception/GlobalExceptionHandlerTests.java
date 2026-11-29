package br.edu.ifrn.demo01.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTests {

    @Test
    void erroInesperadoRetorna500SemExporDetalhesDaExcecao() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/teste");

        ResponseEntity<ErroResposta> resposta = handler.tratarErroInterno(
                new IllegalStateException("detalhe interno sensível"),
                request
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals("Ocorreu um erro interno ao processar a requisição", resposta.getBody().mensagem());
    }
}

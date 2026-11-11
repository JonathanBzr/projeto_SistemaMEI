package br.edu.ifrn.demo01.exception;

import java.time.Instant;
import java.util.List;

public record ErroResposta(
    Instant timestamp,
    Integer status,
    String erro,
    String mensagem,
    List<ErroCampoDTO> detalhes
) {}
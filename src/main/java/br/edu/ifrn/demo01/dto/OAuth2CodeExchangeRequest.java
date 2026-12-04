package br.edu.ifrn.demo01.dto;

import jakarta.validation.constraints.NotBlank;

public record OAuth2CodeExchangeRequest(
        @NotBlank(message = "O código OAuth2 é obrigatório")
        String code
) {
}

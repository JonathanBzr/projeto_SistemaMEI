package br.edu.ifrn.demo01.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemVendaRequestDTO(
    @NotNull(message = "O ID do item é obrigatório")
    @Positive(message = "O ID do item deve ser maior que zero")
    Long itemId,

    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    Integer quantidade
) {}
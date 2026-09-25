package br.edu.ifrn.demo01.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record VendaRequestDTO(
    Long clienteId, // Pode ser opcional ou obrigatório conforme a regra do negócio

    @NotEmpty(message = "A venda deve conter pelo menos um item")
    @Valid
    List<ItemVendaRequestDTO> itens
) {}
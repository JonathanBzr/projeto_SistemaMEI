package br.edu.ifrn.demo01.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record VendaRequestDTO(
    @Positive(message = "O ID do cliente deve ser maior que zero")
    Long clienteId, // Pode ser opcional ou obrigatório conforme a regra do negócio

    String formaPagamento,

    @NotEmpty(message = "A venda deve conter pelo menos um item")
    @Valid
    List<ItemVendaRequestDTO> itens
) {}
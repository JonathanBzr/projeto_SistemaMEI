package br.edu.ifrn.demo01.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemRequestDTO(
    @NotBlank(message = "O nome é obrigatório")
    String nome,

    @NotBlank(message = "O SKU é obrigatório")
    String sku,

    @NotNull(message = "O preço de venda é obrigatório")
    @Min(value = 0, message = "O preço de venda deve ser maior ou igual a zero")
    BigDecimal precoVenda,

    @NotNull(message = "O custo é obrigatório")
    @Min(value = 0, message = "O custo deve ser maior ou igual a zero")
    BigDecimal custo,

    @NotNull(message = "A quantidade em estoque é obrigatória")
    @Min(value = 0, message = "A quantidade em estoque deve ser maior ou igual a zero")
    Integer qtdEstoque
) {}
package br.edu.ifrn.demo01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ItemRequestDTO(
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
    String nome,

    @NotBlank(message = "O SKU é obrigatório")
    @Size(max = 50, message = "O SKU deve ter no máximo 50 caracteres")
    String sku,

    @NotNull(message = "O preço de venda é obrigatório")
    @Positive(message = "O preço de venda deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O preço de venda deve ter até 10 dígitos inteiros e 2 decimais")
    BigDecimal precoVenda,

    @NotNull(message = "O custo é obrigatório")
    @PositiveOrZero(message = "O custo não pode ser negativo")
    @Digits(integer = 10, fraction = 2, message = "O custo deve ter até 10 dígitos inteiros e 2 decimais")
    BigDecimal custo,

    @NotNull(message = "A quantidade em estoque é obrigatória")
    @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
    Integer qtdEstoque
) {}
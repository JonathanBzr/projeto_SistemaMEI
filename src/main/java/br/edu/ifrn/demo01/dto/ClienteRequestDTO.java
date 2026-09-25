package br.edu.ifrn.demo01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ClienteRequestDTO(
    @NotBlank(message = "O nome é obrigatório")
    String nome,

    @NotBlank(message = "O CPF/CNPJ é obrigatório")
    @Pattern(regexp = "^(\\d{11}|\\d{14})$", message = "CPF/CNPJ deve conter exatamente 11 números (CPF) ou 14 números (CNPJ)")
    String cpfCnpj,

    String telefone,
    String email
) {}
package br.edu.ifrn.demo01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
    String nome,

    @NotBlank(message = "O CPF/CNPJ é obrigatório")
    @Pattern(regexp = "^(\\d{11}|\\d{14})$", message = "CPF/CNPJ deve conter exatamente 11 números (CPF) ou 14 números (CNPJ)")
    String cpfCnpj,

    @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
    String telefone,

    @Email(message = "E-mail inválido")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
    String email
) {}
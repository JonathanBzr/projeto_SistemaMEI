package br.edu.ifrn.demo01.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import br.edu.ifrn.demo01.model.Cliente;

public record ClienteResponseDTO(
    Long id,

    @NotBlank
    String nome,

    @NotBlank(message = "O CPF/CNPJ é obrigatório")
    @Pattern(regexp = "\\d{11}|\\d{14}", message = "O CPF deve ter 11 dígitos ou o CNPJ 14 dígitos (apenas números)")
    String cpfCnpj,
    
    @NotBlank(message = "O telefone é obrigatório")
    String telefone,
    
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    String email
) {
    public ClienteResponseDTO(Cliente cliente) {
        this(cliente.getId(), cliente.getNome(), cliente.getCpfCnpj(), cliente.getTelefone(), cliente.getEmail());
    }
}

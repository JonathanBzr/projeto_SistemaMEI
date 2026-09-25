package br.edu.ifrn.demo01.dto;

import br.edu.ifrn.demo01.model.Cliente;

public record ClienteResponseDTO(
    Long id,
    String nome,
    String cpfCnpj,
    String telefone,
    String email
) {
    public ClienteResponseDTO(Cliente cliente) {
        this(cliente.getId(), cliente.getNome(), cliente.getCpfCnpj(), cliente.getTelefone(), cliente.getEmail());
    }
}
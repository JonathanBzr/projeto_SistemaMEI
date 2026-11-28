package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ClienteRequestDTO;
import br.edu.ifrn.demo01.dto.ClienteResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Cliente;
import br.edu.ifrn.demo01.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        if (clienteRepository.existsByCpfCnpj(dto.cpfCnpj())) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com este CPF/CNPJ.");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setCpfCnpj(dto.cpfCnpj());
        cliente.setTelefone(dto.telefone());
        cliente.setEmail(dto.email());

        cliente = clienteRepository.save(cliente);
        return new ClienteResponseDTO(cliente);
    }

    public List<ClienteResponseDTO> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(ClienteResponseDTO::new)
                .toList();
    }

    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado com o ID: " + id));
        return new ClienteResponseDTO(cliente);
    }
}
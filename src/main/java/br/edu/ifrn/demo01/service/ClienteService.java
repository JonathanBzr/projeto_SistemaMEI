package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ClienteRequestDTO;
import br.edu.ifrn.demo01.dto.ClienteResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Cliente;
import br.edu.ifrn.demo01.pattern.factory.DtoFactory;
import br.edu.ifrn.demo01.repository.ClienteRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Camada de regra de negócio de clientes, independente do protocolo HTTP.
 * Coordena a persistência, valida regras de cadastro e converte entidades em DTOs.
 */
@Slf4j
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        log.info("[SERVICE] Iniciando cadastro de cliente");
        if (clienteRepository.existsByCpfCnpj(dto.cpfCnpj())) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com este CPF/CNPJ.");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setCpfCnpj(dto.cpfCnpj());
        cliente.setTelefone(dto.telefone());
        cliente.setEmail(dto.email());

        cliente = clienteRepository.save(cliente);
        return DtoFactory.criarClienteResponse(cliente);
    }

    public List<ClienteResponseDTO> listarTodos() {
        log.info("[SERVICE] Listando clientes");
        return clienteRepository.findAll()
                .stream()
                .map(DtoFactory::criarClienteResponse)
                .toList();
    }

    public ClienteResponseDTO buscarPorId(Long id) {
        log.info("[SERVICE] Buscando cliente por identificador");
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado com o ID: " + id));
        return DtoFactory.criarClienteResponse(cliente);
    }
}
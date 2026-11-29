package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório de persistência de {@link Cliente}.
 * Estende {@link JpaRepository} para obter operações CRUD; o Spring Data JPA
 * gera a implementação e deriva a consulta de {@code existsByCpfCnpj} pelo nome.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    /** Verifica se o CPF/CNPJ informado já pertence a um cliente cadastrado. */
    boolean existsByCpfCnpj(String cpfCnpj);
}
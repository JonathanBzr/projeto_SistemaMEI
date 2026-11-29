package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório de persistência de {@link Usuario}.
 * Ao estender {@link JpaRepository}, recebe operações CRUD e paginação do Spring Data JPA.
 * O Spring cria a implementação e deriva queries adicionais do nome dos métodos, como
 * {@code findByEmail} e {@code existsByEmail}.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    /** Busca um usuário pelo e-mail, sem exigir que exista um resultado. */
    Optional<Usuario> findByEmail(String email);

    /** Verifica se já há um usuário cadastrado com o e-mail informado. */
    boolean existsByEmail(String email);
}
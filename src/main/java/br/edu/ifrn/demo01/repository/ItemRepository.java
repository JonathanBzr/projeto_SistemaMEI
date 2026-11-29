package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório de persistência de {@link Item}.
 * {@link JpaRepository} fornece operações CRUD; o Spring Data JPA implementa esta
 * interface e cria queries derivando filtros dos nomes dos métodos, como
 * {@code existsBySku} e {@code findByAtivoTrue}.
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    /** Verifica se o SKU já está cadastrado. */
    boolean existsBySku(String sku);

    /** Retorna somente os itens cujo campo {@code ativo} está marcado como verdadeiro. */
    List<Item> findByAtivoTrue();
}
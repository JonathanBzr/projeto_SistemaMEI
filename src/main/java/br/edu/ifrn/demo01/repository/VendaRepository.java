package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositório de persistência de {@link Venda}.
 * {@link JpaRepository} fornece operações CRUD e o Spring Data JPA implementa
 * consultas derivadas do nome dos métodos; consultas específicas podem ser
 * declaradas em JPQL com {@code @Query}.
 */
@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {

    /** Busca todas as vendas associadas ao identificador do vendedor informado. */
    List<Venda> findAllByVendedorId(Long vendedorId);

    /**
     * Soma os valores das vendas realizadas no ano e, opcionalmente, no mês informados.
     * {@code COALESCE} devolve zero quando não há vendas correspondentes.
     */
    @Query("""
        SELECT COALESCE(SUM(v.valorTotal), 0)
        FROM Venda v
        WHERE v.status = 'REALIZADA'
        AND YEAR(v.dataHora) = :ano
        AND (:mes IS NULL OR MONTH(v.dataHora) = :mes)
    """)
    BigDecimal somarFaturamentoPorAnoEMes(@Param("ano") int ano, @Param("mes") Integer mes);

    /** Conta as vendas realizadas no ano e, se informado, no mês selecionado. */
    @Query("""
        SELECT COUNT(v)
        FROM Venda v
        WHERE v.status = 'REALIZADA'
        AND YEAR(v.dataHora) = :ano
        AND (:mes IS NULL OR MONTH(v.dataHora) = :mes)
    """)
    Long contarVendasPorAnoEMes(@Param("ano") int ano, @Param("mes") Integer mes);
}
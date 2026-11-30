package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Venda;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * Repositório de persistência de {@link Venda}.
 * {@link JpaRepository} fornece operações CRUD e o Spring Data JPA implementa
 * consultas derivadas do nome dos métodos; consultas específicas podem ser
 * declaradas em JPQL com {@code @Query}.
 */
@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {

    /**
     * Busca vendas com cliente e vendedor na consulta principal, evitando N+1 para essas
     * relações. A coleção de itens continua LAZY e a paginação pode executar a consulta de contagem.
     */
    @Query(value = """
        SELECT v
        FROM Venda v
        LEFT JOIN FETCH v.cliente
        LEFT JOIN FETCH v.vendedor
        """,
        countQuery = "SELECT COUNT(v) FROM Venda v")
    Page<Venda> findAllComClienteEVendedor(Pageable pageable);

    /** Aplica o mesmo JOIN FETCH da listagem geral, restrito às vendas do vendedor informado. */
    @Query(value = """
        SELECT v
        FROM Venda v
        LEFT JOIN FETCH v.cliente
        LEFT JOIN FETCH v.vendedor
        WHERE v.vendedor.id = :vendedorId
        """,
        countQuery = "SELECT COUNT(v) FROM Venda v WHERE v.vendedor.id = :vendedorId")
    Page<Venda> findAllComClienteEVendedorByVendedorId(
            // Liga o argumento Java ao parâmetro nomeado da JPQL, sem concatenar valores na query.
            @Param("vendedorId") Long vendedorId,
            Pageable pageable);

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
    // @Param faz binding dos valores nomeados e evita montar JPQL por concatenação de strings.
    BigDecimal somarFaturamentoPorAnoEMes(@Param("ano") int ano, @Param("mes") Integer mes);

    /** Conta as vendas realizadas no ano e, se informado, no mês selecionado. */
    @Query("""
        SELECT COUNT(v)
        FROM Venda v
        WHERE v.status = 'REALIZADA'
        AND YEAR(v.dataHora) = :ano
        AND (:mes IS NULL OR MONTH(v.dataHora) = :mes)
    """)
    // Os parâmetros nomeados mantêm os valores separados da estrutura da consulta.
    Long contarVendasPorAnoEMes(@Param("ano") int ano, @Param("mes") Integer mes);
}
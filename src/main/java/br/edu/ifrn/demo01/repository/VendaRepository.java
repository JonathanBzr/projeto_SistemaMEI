package br.edu.ifrn.demo01.repository;

import br.edu.ifrn.demo01.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {

    List<Venda> findAllByVendedorId(Long vendedorId);

    @Query("""
        SELECT COALESCE(SUM(v.valorTotal), 0)
        FROM Venda v
        WHERE v.status = 'REALIZADA'
        AND YEAR(v.dataHora) = :ano
        AND (:mes IS NULL OR MONTH(v.dataHora) = :mes)
    """)
    BigDecimal somarFaturamentoPorAnoEMes(@Param("ano") int ano, @Param("mes") Integer mes);

    @Query("""
        SELECT COUNT(v)
        FROM Venda v
        WHERE v.status = 'REALIZADA'
        AND YEAR(v.dataHora) = :ano
        AND (:mes IS NULL OR MONTH(v.dataHora) = :mes)
    """)
    Long contarVendasPorAnoEMes(@Param("ano") int ano, @Param("mes") Integer mes);
}
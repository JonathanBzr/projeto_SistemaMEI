package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA que representa uma venda e seus dados persistidos em {@code tb_venda}.
 * Lombok {@code @Data} gera getters, setters, {@code equals}, {@code hashCode} e
 * {@code toString}; {@code @NoArgsConstructor} e {@code @AllArgsConstructor} geram
 * construtores sem argumentos e com todos os campos, respectivamente.
 */
@Entity
// Mapeia esta entidade para a tabela de vendas do banco.
@Table(name = "tb_venda")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Venda {

    // Muitas vendas podem estar associadas ao mesmo cliente ou vendedor.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendedor_id")
    private Usuario vendedor;
    
    // Identificador único, gerado pelo banco no momento da inserção.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dataHora = LocalDateTime.now();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal; // Alterado de Double para BigDecimal

    @Column(precision = 10, scale = 2)
    private BigDecimal desconto = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 20)
    private String formaPagamento = "NAO_INFORMADO";

    // A relação é mapeada pelo campo "venda" em ItemVenda e persiste os itens em cascata.
    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL)
    private List<ItemVenda> itens = new ArrayList<>();
}
package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

/**
 * Entidade JPA que registra uma linha de venda em {@code tb_item_venda}.
 * Além das relações com venda e item, guarda preço, custo e subtotal no momento
 * da operação para preservar o histórico mesmo que os dados do item mudem.
 * Lombok {@code @Data} gera métodos de acesso e utilitários; os construtores
 * sem argumentos e completo são gerados por {@code @NoArgsConstructor} e
 * {@code @AllArgsConstructor}.
 */
@Entity
// Define a tabela que armazena as linhas e quantidades de cada venda.
@Table(name = "tb_item_venda")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemVenda {

    // Chave primária gerada pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Cada linha pertence a uma venda e a um item do catálogo.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venda_id")
    private Venda venda;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    private Integer quantidade;
    private BigDecimal precoVendido;
    private BigDecimal custoNoMomentoDaVenda;
    private BigDecimal subTotal;
}
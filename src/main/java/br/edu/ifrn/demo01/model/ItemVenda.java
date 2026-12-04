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
 * Cada linha pertence a uma venda, que pode ter várias linhas; a API usa DTOs em vez
 * de serializar diretamente a relação bidirecional, evitando loop infinito no JSON.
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

    // Muitas linhas podem pertencer à mesma venda ou referenciar o mesmo item (N:1).
    // LAZY adia o carregamento dessas entidades e reduz dados carregados sem necessidade.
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
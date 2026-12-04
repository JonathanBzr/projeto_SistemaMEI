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
 * Uma venda aponta para um cliente e um vendedor, enquanto pode possuir várias linhas
 * {@link ItemVenda}; a API usa DTOs para não serializar o grafo bidirecional e entrar em loop JSON.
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

    // N vendas podem apontar para o mesmo cliente ou vendedor. LAZY só carrega esses dados
    // quando necessários, evitando consumo desnecessário de memória e consultas.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    // O carregamento LAZY evita buscar o vendedor automaticamente em toda consulta de venda.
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

    // Uma venda tem muitas linhas (1:N); ItemVenda é o lado que guarda a FK "venda_id".
    // OneToMany é LAZY por padrão. A API converte as entidades em DTOs para evitar recursão JSON.
    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL)
    private List<ItemVenda> itens = new ArrayList<>();
}
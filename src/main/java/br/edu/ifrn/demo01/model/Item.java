package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidade JPA que representa um produto do MEI e é persistida em {@code tb_item}.
 * Mantém os dados comerciais, a disponibilidade e a versão usada no controle
 * concorrente do estoque.
 */
@Entity
// Associa esta entidade à tabela de itens do banco.
@Table(name = "tb_item")
public class Item {

    // Chave primária gerada pelo banco ao inserir o item.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 150)
    private String nome;
    @Column(nullable = false, unique = true, length = 50)
    private String sku;
    private BigDecimal precoVenda;
    private BigDecimal custo;
    private Integer qtdEstoque;

    @Column(nullable = false)
    private Boolean ativo = true;

    // JPA incrementa esta versão e detecta atualizações concorrentes, evitando sobrescrita silenciosa.
    @Version
    private Long version;

    public Item() {}

    /**
     * Abate a quantidade vendida quando o estoque foi inicializado.
     * A verificação de disponibilidade é feita pelo serviço antes desta alteração.
     */
    public void abaterEstoque(Integer quantidade) {
        if (this.qtdEstoque != null) {
            this.qtdEstoque -= quantidade;
        }
    }

    /**
     * Devolve ao estoque a quantidade de uma venda cancelada, se o saldo estiver inicializado.
     */
    public void devolverEstoque(Integer quantidade) {
        if (this.qtdEstoque != null) {
            this.qtdEstoque += quantidade;
        }
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }

    public BigDecimal getCusto() {
        return custo;
    }

    public void setCusto(BigDecimal custo) {
        this.custo = custo;
    }

    public Integer getQtdEstoque() {
        return qtdEstoque;
    }

    public void setQtdEstoque(Integer qtdEstoque) {
        this.qtdEstoque = qtdEstoque;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
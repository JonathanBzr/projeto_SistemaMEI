package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String sku;
    private Double precoVenda;
    private Double custo;
    private Integer qtdEstoque;
    private Boolean ativo = true; // Para Soft Delete

    // Bloqueio Otimista: Previne venda simultânea do mesmo item se não houver estoque
    @Version
    private Integer version;

    public void abaterEstoque(Integer quantidade) {
        if (this.qtdEstoque < quantidade) {
            throw new RuntimeException("Estoque insuficiente para o item: " + this.nome);
        }
        this.qtdEstoque -= quantidade;
    }

    public void devolverEstoque(Integer quantidade) {
        this.qtdEstoque += quantidade;
    }
}
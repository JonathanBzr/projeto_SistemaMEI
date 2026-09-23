package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String sku;
    private BigDecimal precoVenda; // Alterado de Double para BigDecimal
    private BigDecimal custo;      // Alterado de Double para BigDecimal
    private Integer qtdEstoque;

    private Boolean ativo = true;  // Mantido: Soft Delete

    @Version
    private Integer version;       // Mantido: Bloqueio Otimista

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
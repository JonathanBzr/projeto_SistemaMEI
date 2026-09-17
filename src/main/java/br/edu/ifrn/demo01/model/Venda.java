package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
public class Venda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long clienteId; // Opcional
    private String formaPagamento;
    private Double valorTotal;
    private LocalDateTime dataHora = LocalDateTime.now();
    private String status = "CONCLUIDA"; // CONCLUIDA, CANCELADA

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL)
    private List<ItemVenda> itens = new ArrayList<>();
}
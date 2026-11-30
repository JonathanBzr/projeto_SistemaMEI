package br.edu.ifrn.demo01.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidade JPA que representa um cliente e seus dados persistidos em {@code tb_cliente}.
 * Lombok {@code @Data} gera getters, setters e métodos utilitários; as anotações
 * {@code @NoArgsConstructor} e {@code @AllArgsConstructor} geram construtores
 * sem argumentos e com todos os campos.
 */
@Entity
// Informa ao JPA o nome da tabela associada a esta entidade.
@Table(name = "tb_cliente")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    // Identificador primário gerado automaticamente pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    // Um CPF/CNPJ não pode ser nulo nem duplicado entre os clientes.
    @Column(nullable = false, unique = true, length = 14)
    private String cpfCnpj;

    @Column(length = 20)
    private String telefone;

    @Column(length = 150)
    private String email;
}
package br.edu.ifrn.demo01.model;

/**
 * Perfis de autorização usados pela aplicação.
 * Não é uma entidade/tabela independente: {@code Usuario.role} persiste estes
 * valores como texto por meio de {@code @Enumerated(EnumType.STRING)}.
 */
public enum Role {
    ROLE_MEI,
    ROLE_VENDEDOR
}
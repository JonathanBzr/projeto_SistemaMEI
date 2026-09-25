package br.edu.ifrn.demo01.dto;

public record TokenResponseDTO(
    String token,
    String tipo
) {
    public TokenResponseDTO(String token) {
        this(token, "Bearer");
    }
}
package br.edu.ifrn.demo01.exception;

/** Detalhe de validação que identifica o campo rejeitado e o motivo da rejeição. */
public record ErroCampoDTO(String campo, String mensagem) {}
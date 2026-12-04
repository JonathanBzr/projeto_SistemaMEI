package br.edu.ifrn.demo01.pattern.factory;

/** Abstração do produto de notificação utilizado pela Factory de estoque. */
public interface NotificadorEstoque {

    void enviarAlerta(String nomeProduto, int estoqueRestante);
}

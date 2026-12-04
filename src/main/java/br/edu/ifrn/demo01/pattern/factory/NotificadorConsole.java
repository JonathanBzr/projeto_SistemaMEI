package br.edu.ifrn.demo01.pattern.factory;

import lombok.extern.slf4j.Slf4j;

/** Implementação de console do notificador de estoque, criada pela NotificadorFactory. */
@Slf4j
public class NotificadorConsole implements NotificadorEstoque {

    @Override
    public void enviarAlerta(String nomeProduto, int estoqueRestante) {
        log.warn("[ESTOQUE] Alerta de estoque baixo: {} - unidades restantes: {}",
                nomeProduto, estoqueRestante);
    }
}

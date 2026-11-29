package br.edu.ifrn.demo01.pattern.factory;

import org.springframework.stereotype.Component;

/**
 * Factory do notificador de estoque: centraliza a criação da implementação concreta
 * e desacopla os serviços consumidores da instanciação de NotificadorConsole.
 */
@Component
public class NotificadorFactory {

    public NotificadorEstoque criarNotificador() {
        return new NotificadorConsole();
    }
}

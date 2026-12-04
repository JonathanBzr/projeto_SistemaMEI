package br.edu.ifrn.demo01.config;

import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Inicializador de dados executado pelo Spring Boot na inicialização da aplicação.
 * Como implementa {@link CommandLineRunner}, o método {@code run} é chamado após
 * a criação do contexto; cria a conta administrativa MEI somente quando o repositório
 * ainda está vazio e armazena a senha codificada pelo {@link PasswordEncoder}.
 * Lombok {@code @RequiredArgsConstructor} gera o construtor para injetar as dependências finais.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${INITIAL_ADMIN_EMAIL:admin@mei.local}")
    private String adminEmail;

    @Value("${INITIAL_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        // Evita recriar a conta inicial sempre que a aplicação for reiniciada.
        if (usuarioRepository.count() == 0) {
            if (adminPassword.isBlank()) {
                throw new IllegalStateException(
                        "Defina INITIAL_ADMIN_PASSWORD antes de inicializar uma base sem usuários.");
            }

            Usuario meiInicial = new Usuario();
            meiInicial.setNome("Administrador MEI");
            meiInicial.setEmail(adminEmail);
            meiInicial.setSenha(passwordEncoder.encode(adminPassword));
            meiInicial.setRole(Role.ROLE_MEI);

            usuarioRepository.save(meiInicial);
        }
    }
}
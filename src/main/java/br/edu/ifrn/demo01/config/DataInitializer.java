package br.edu.ifrn.demo01.config;

import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario meiInicial = new Usuario();
            meiInicial.setNome("Administrador MEI");
            meiInicial.setEmail("admin@mei.local");
            meiInicial.setSenha(passwordEncoder.encode("admin123"));
            meiInicial.setRole(Role.ROLE_MEI);

            usuarioRepository.save(meiInicial);
            System.out.println(">>> [DataInitializer] Usuário MEI inicial criado com sucesso: admin@mei.local / admin123");
        }
    }
}
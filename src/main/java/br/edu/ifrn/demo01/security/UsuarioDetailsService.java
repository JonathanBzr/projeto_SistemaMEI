package br.edu.ifrn.demo01.security;

import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Ponte entre os usuarios persistidos no banco e o UserDetailsService do Spring Security.
 * O AuthenticationManager usa este bean durante o login tradicional com email e senha.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                // Mensagem generica evita confirmar se um email esta cadastrado.
                .orElseThrow(() ->
                        new UsernameNotFoundException("Credenciais inválidas."));

        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenha())
                .roles(usuario.getRole().name().replace("ROLE_", ""))
                .build();
    }
}

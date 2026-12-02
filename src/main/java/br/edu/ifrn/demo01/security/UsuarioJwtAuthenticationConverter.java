package br.edu.ifrn.demo01.security;

import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adapta um JWT já validado pelo Resource Server ao principal Usuario utilizado
 * pelos controllers e serviços da aplicação.
 */
@Component
public class UsuarioJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository usuarioRepository;

    public UsuarioJwtAuthenticationConverter(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String email = jwt.getSubject();
        String roleClaim = jwt.getClaimAsString("role");
        if (email == null || email.isBlank()) {
            throw new InvalidBearerTokenException("Token inválido.");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidBearerTokenException("Token inválido."));

        Role role;
        try {
            role = Role.valueOf(roleClaim);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new InvalidBearerTokenException("Token inválido.");
        }

        if (usuario.getRole() != role) {
            throw new InvalidBearerTokenException("Token inválido.");
        }

        return UsernamePasswordAuthenticationToken.authenticated(
                usuario,
                null,
                List.of(new SimpleGrantedAuthority(usuario.getRole().name()))
        );
    }
}

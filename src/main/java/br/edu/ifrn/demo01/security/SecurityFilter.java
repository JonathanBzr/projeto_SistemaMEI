package br.edu.ifrn.demo01.security;

import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro executado uma vez por requisição protegida: procura o Bearer JWT no cabeçalho,
 * valida sua assinatura/expiração, confere usuário e perfil no repositório e injeta a
 * autenticação em {@link SecurityContextHolder}. Ao final, sempre continua a cadeia
 * de filtros para que a autorização do Spring processe a requisição.
 */
@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public SecurityFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // A ausência de Bearer token não impede endpoints públicos; apenas não autentica a requisição.
        String token = recuperarToken(request);

        if (token != null && jwtService.isTokenValido(token)) {
            String email = jwtService.getEmailDoToken(token);
            Role roleNoToken = jwtService.getRoleDoToken(token);
            Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

            if (usuario != null && usuario.getRole() == roleNoToken) {
                // O principal e a autoridade são disponibilizados às regras de autorização do Spring.
                UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                    usuario,
                    null,
                    List.of(new SimpleGrantedAuthority(usuario.getRole().name()))
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        // Remove o prefixo do esquema HTTP antes de entregar o JWT ao serviço validador.
        return authHeader.replace("Bearer ", "");
    }
}
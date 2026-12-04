package br.edu.ifrn.demo01.security;

import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Conclui o fluxo de sucesso do login OAuth2/OIDC do Google: obtém os atributos
 * fornecidos pelo provedor, localiza ou cria o usuário local e emite um código temporário
 * de uso único. O frontend troca esse código por um JWT sem expor o token na URL.
 */
@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UsuarioRepository usuarioRepository;
    private final OAuth2LoginCodeService loginCodeService;
    private final ObjectProvider<PasswordEncoder> passwordEncoderProvider;

    public OAuth2SuccessHandler(
            UsuarioRepository usuarioRepository,
            OAuth2LoginCodeService loginCodeService,
            ObjectProvider<PasswordEncoder> passwordEncoderProvider
    ) {
        this.usuarioRepository = usuarioRepository;
        this.loginCodeService = loginCodeService;
        this.passwordEncoderProvider = passwordEncoderProvider;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        // O provedor precisa entregar um principal OAuth2 e um e-mail para vincular a conta local.
        if (!(authentication.getPrincipal() instanceof OAuth2User oauth2User)) {
                throw new ServletException("Google authentication did not return an OAuth2 user.");
        }

        String email = oauth2User.getAttribute("email");
        if (email == null || email.isBlank()) {
                throw new ServletException("Google account did not provide an email address.");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseGet(() -> criarUsuario(oauth2User, email));
        String code = loginCodeService.issue(usuario.getEmail());

        // Fragmentos não são enviados em requisições HTTP nem incluídos nos access logs do servidor.
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.sendRedirect(request.getContextPath() + "/index.html#oauth_code=" + code);
    }

    private Usuario criarUsuario(OAuth2User oauth2User, String email) {
        // Contas criadas por OAuth2 começam como vendedor e recebem senha aleatória armazenada em hash.
        String nome = oauth2User.getAttribute("name");
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNome(nome == null || nome.isBlank() ? email : nome);
        usuario.setSenha(passwordEncoderProvider.getObject().encode(UUID.randomUUID().toString()));
        usuario.setRole(Role.ROLE_VENDEDOR);
        return usuarioRepository.save(usuario);
    }
}

package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.LoginRequestDTO;
import br.edu.ifrn.demo01.dto.RegisterRequestDTO;
import br.edu.ifrn.demo01.dto.TokenResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import br.edu.ifrn.demo01.security.JwtService;
import br.edu.ifrn.demo01.security.OAuth2LoginCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Camada de regra de negócio de autenticação, independente do protocolo HTTP.
 * Valida cadastro e credenciais, protege senhas com hash e solicita a emissão de tokens.
 */
@Slf4j
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final OAuth2LoginCodeService loginCodeService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            OAuth2LoginCodeService loginCodeService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.loginCodeService = loginCodeService;
    }

    public TokenResponseDTO registrar(RegisterRequestDTO dto) {
        log.info("[SERVICE] Iniciando registro de usuário");
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new RegraNegocioException("E-mail já cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
        usuario.setRole(Role.ROLE_VENDEDOR);

        usuarioRepository.save(usuario);

        String token = jwtService.gerarToken(usuario.getEmail(), usuario.getRole());
        return new TokenResponseDTO(token);
    }

    public TokenResponseDTO login(LoginRequestDTO dto) {
        log.info("[SERVICE] Iniciando autenticação de usuário");
        // UserDetailsService busca o usuario no banco e o PasswordEncoder confere o hash.
        // A excecao BadCredentialsException sera convertida pelo handler global em HTTP 401.
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        dto.email(),
                        dto.senha()
                )
        );

        Usuario usuario = usuarioRepository.findByEmail(dto.email())
                .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas."));

        String token = jwtService.gerarToken(usuario.getEmail(), usuario.getRole());
        return new TokenResponseDTO(token);
    }

    public TokenResponseDTO trocarCodigoOAuth2(String code) {
        String email = loginCodeService.consume(code)
                .orElseThrow(() -> new BadCredentialsException("Código OAuth2 inválido ou expirado."));
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Código OAuth2 inválido ou expirado."));
        return new TokenResponseDTO(jwtService.gerarToken(usuario.getEmail(), usuario.getRole()));
    }
}
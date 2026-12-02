package br.edu.ifrn.demo01.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import br.edu.ifrn.demo01.exception.ErroCampoDTO;
import br.edu.ifrn.demo01.exception.ErroResposta;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

/**
 * Configuração central da camada de segurança: declara autenticação, autorização,
 * CORS, codificação de senhas e integração do Resource Server JWT e do login OAuth2.
 * {@code @EnableMethodSecurity} ativa verificações como {@code @PreAuthorize}
 * nos endpoints e serviços.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final UsuarioJwtAuthenticationConverter jwtAuthenticationConverter;
    private final ObjectMapper objectMapper;
    private final String allowedOrigins;

    public SecurityConfig(
            OAuth2SuccessHandler oAuth2SuccessHandler,
            UsuarioJwtAuthenticationConverter jwtAuthenticationConverter,
            ObjectMapper objectMapper,
            @Value("${app.cors.allowed-origins:http://localhost:5500,http://127.0.0.1:5500}")
            String allowedOrigins
    ) {
        this.oAuth2SuccessHandler = oAuth2SuccessHandler;
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
        this.objectMapper = objectMapper;
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // APIs REST autenticadas por token não precisam que o navegador envie CSRF.
                .csrf(csrf -> csrf.disable())

                // Controla quais dominios e metodos HTTP podem chamar a API.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))

                // OAuth2 precisa de sessão transitória para o fluxo Google. API REST continua
                // autenticando cada requisição pelo Bearer JWT, sem confiar em JSESSIONID.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

                // Conclui o fluxo de login pelo Google e entrega o JWT da aplicação ao frontend.
                .oauth2Login(oauth2 -> oauth2.successHandler(oAuth2SuccessHandler))

                // O Resource Server valida assinatura, validade e claims do Bearer JWT.
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler())
                )

                .authorizeHttpRequests(authorize -> authorize
                        // Autenticação, callbacks OAuth2, console H2 e arquivos públicos não exigem JWT.
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/oauth2/**", "/login/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(
                            "/", "/index.html", "/dashboard.html",
                            "/*.js", "/*.css", "/*.ico", "/*.png"
                        ).permitAll()
                        // Qualquer outra rota exige uma identidade autenticada.
                        .anyRequest().authenticated()
                )

                // Converte falhas de autenticacao e autorizacao em JSON estruturado.
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler())
                )

                .build();
    }

    private AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, exception) ->
                responder(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "Não autenticado",
                        "É necessário informar um token válido");
    }

    private AccessDeniedHandler accessDeniedHandler() {
        return (request, response, exception) ->
                responder(response, HttpServletResponse.SC_FORBIDDEN,
                        "Acesso Negado",
                        "O usuário não tem permissão para executar esta operação");
    }

    /**
     * Define o formato padrão das respostas 401 e 403 da API.
     * Os detalhes internos das falhas não são enviados ao cliente.
     */
    private void responder(
            HttpServletResponse response,
            int status,
            String erro,
            String mensagem
    ) throws IOException {
        ErroResposta corpo = new ErroResposta(
                Instant.now(),
                status,
                erro,
                mensagem,
                List.<ErroCampoDTO>of()
        );

        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), corpo);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Em vez de aceitar qualquer origem, aceita somente os dominios configurados.
        config.setAllowedOrigins(
                java.util.Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .filter(origin -> !origin.isBlank())
                        .toList()
        );
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
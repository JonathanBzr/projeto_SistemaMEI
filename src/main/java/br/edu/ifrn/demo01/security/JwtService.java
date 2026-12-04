package br.edu.ifrn.demo01.security;

import br.edu.ifrn.demo01.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import java.time.Instant;

/**
 * Serviço de infraestrutura que emite, lê e valida JWTs (JSON Web Tokens), credenciais
 * assinadas que carregam claims, como a identidade e o perfil, entre chamadas da API.
 * O token é assinado com HMAC e a validação delega assinatura, validade temporal e claims
 * ao decodificador configurado pelo Spring Security.
 * Tokens, chaves e dados de autenticação não devem ser registrados nos logs.
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final long expiration;

    public JwtService(
            JwtEncoder jwtEncoder,
            JwtDecoder jwtDecoder,
            @Value("${jwt.expiration:86400000}") long expiration
    ) {
        if (expiration <= 0) {
            throw new IllegalArgumentException("jwt.expiration deve ser maior que zero.");
        }
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.expiration = expiration;
    }

    /** Emite um JWT com e-mail como subject, perfil como claim e data de expiração. */
    public String gerarToken(String email, Role role) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(email)
                .issuedAt(agora)
                .expiresAt(agora.plusMillis(expiration))
                .claim("role", role.name())
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        )).getTokenValue();
    }

    /** Extrai o subject do token depois de verificar assinatura e validade. */
    public String getEmailDoToken(String token) {
        return decode(token).getSubject();
    }

    /** Extrai o perfil autorizado do token verificado. */
    public Role getRoleDoToken(String token) {
        return Role.valueOf(decode(token).getClaimAsString("role"));
    }

    /** Decodifica o JWT validando sua assinatura e sua validade temporal. */
    private Jwt decode(String token) {
        return jwtDecoder.decode(token);
    }

    /** Retorna se o token contém identidade e perfil válidos e ainda pode ser utilizado. */
    public boolean isTokenValido(String token) {
        try {
            Jwt jwt = decode(token);
            String role = jwt.getClaimAsString("role");
            return jwt.getSubject() != null && role != null && Role.valueOf(role) != null;
        } catch (org.springframework.security.oauth2.jwt.JwtException
                 | IllegalArgumentException exception) {
            return false;
        }
    }
}
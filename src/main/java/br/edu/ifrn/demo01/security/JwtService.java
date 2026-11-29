package br.edu.ifrn.demo01.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import br.edu.ifrn.demo01.model.Role;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Serviço de infraestrutura que emite, lê e valida JWTs (JSON Web Tokens), credenciais
 * assinadas que carregam claims, como a identidade e o perfil, entre chamadas da API.
 * O token é assinado com uma {@link SecretKey} HMAC derivada do segredo configurado;
 * a validação verifica assinatura, validade temporal e claims antes de confiar nos dados.
 * Tokens, chaves e dados de autenticação não devem ser registrados nos logs.
 */
@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret:minhaChaveSuperSecretaComTamanhoSuficiente123456}")
    private String secret;

    @Value("${jwt.expiration:86400000}") // 24h
    private Long expiration;

    /** Cria a chave HMAC usada para assinar e verificar os tokens. */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** Emite um JWT com e-mail como subject, perfil como claim e data de expiração. */
    public String gerarToken(String email, Role role) {
        log.info("[SECURITY] Gerando token de autenticação");
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role.name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** Extrai o subject do token depois de verificar assinatura e validade. */
    public String getEmailDoToken(String token) {
        log.info("[SECURITY] Extraindo identidade do token");
        return getClaims(token).getSubject();
    }

    /** Extrai o perfil autorizado do token verificado. */
    public Role getRoleDoToken(String token) {
        log.info("[SECURITY] Extraindo perfil do token");
        return Role.valueOf(getClaims(token).get("role", String.class));
    }

    /** Analisa o JWT e devolve seus claims; tokens inválidos causam falha na análise. */
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /** Retorna se o token contém identidade e perfil válidos e ainda pode ser utilizado. */
    public boolean isTokenValido(String token) {
        log.info("[SECURITY] Validando token recebido");
        try {
            Claims claims = getClaims(token);
            return claims.getSubject() != null
                    && Role.valueOf(claims.get("role", String.class)) != null;
        } catch (Exception e) {
            return false;
        }
    }
}
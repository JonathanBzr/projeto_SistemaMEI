package br.edu.ifrn.demo01.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Emite códigos OAuth2 opacos, de uso único e validade curta para não colocar JWTs
 * na URL. O armazenamento em memória atende uma única instância; em cluster, use store
 * compartilhado com operação atômica de consumo.
 */
@Service
public class OAuth2LoginCodeService {

    private static final Duration CODE_LIFETIME = Duration.ofSeconds(60);
    private static final int MAX_CODES = 10_000;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentHashMap<String, Entry> codes = new ConcurrentHashMap<>();

    public String issue(String email) {
        long now = System.currentTimeMillis();
        codes.entrySet().removeIf(entry -> entry.getValue().expiresAt <= now);
        if (codes.size() >= MAX_CODES) {
            throw new IllegalStateException("Limite de códigos OAuth2 temporários atingido.");
        }

        byte[] randomCode = new byte[32];
        secureRandom.nextBytes(randomCode);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(randomCode);
        codes.put(code, new Entry(email, now + CODE_LIFETIME.toMillis()));
        return code;
    }

    public Optional<String> consume(String code) {
        Entry entry = codes.remove(code);
        if (entry == null || entry.expiresAt <= System.currentTimeMillis()) {
            return Optional.empty();
        }
        return Optional.of(entry.email);
    }

    private record Entry(String email, long expiresAt) {
    }
}

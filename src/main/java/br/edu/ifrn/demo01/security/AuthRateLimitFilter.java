package br.edu.ifrn.demo01.security;

import br.edu.ifrn.demo01.exception.ErroResposta;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Limita tentativas nos endpoints públicos de autenticação para reduzir abuso de senha
 * e cadastro. É um limite local por processo; ambientes com múltiplas instâncias também
 * precisam aplicar rate limiting compartilhado no gateway ou em um armazenamento comum.
 */
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final int TOO_MANY_REQUESTS = 429;
    private static final int MAX_BUCKETS = 10_000;
    private static final Policy LOGIN_POLICY = new Policy(10, Duration.ofMinutes(15));
    private static final Policy REGISTER_POLICY = new Policy(5, Duration.ofHours(1));
    private static final Policy EXCHANGE_POLICY = new Policy(10, Duration.ofMinutes(15));

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public AuthRateLimitFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || policyFor(requestPath(request)) == null;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = requestPath(request);
        Policy policy = policyFor(path);
        long now = System.currentTimeMillis();
        String key = request.getRemoteAddr() + ':' + path;

        if (!buckets.containsKey(key) && buckets.size() >= MAX_BUCKETS) {
            buckets.entrySet().removeIf(entry ->
                    now - entry.getValue().windowStartedAt >= entry.getValue().policy.window().toMillis());
        }
        if (!buckets.containsKey(key) && buckets.size() >= MAX_BUCKETS) {
            writeTooManyRequests(response, Duration.ofMinutes(15).toSeconds());
            return;
        }

        Bucket bucket = buckets.compute(key, (ignored, current) -> {
            if (current == null || now - current.windowStartedAt >= policy.window().toMillis()) {
                return new Bucket(now, policy);
            }
            return current;
        });

        if (bucket.attempts.incrementAndGet() > policy.limit()) {
            long secondsRemaining = Math.max(1,
                    (bucket.windowStartedAt + policy.window().toMillis() - now + 999) / 1000);
            writeTooManyRequests(response, secondsRemaining);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Policy policyFor(String path) {
        return switch (path) {
            case "/api/auth/login" -> LOGIN_POLICY;
            case "/api/auth/registrar" -> REGISTER_POLICY;
            case "/api/auth/oauth2/exchange" -> EXCHANGE_POLICY;
            default -> null;
        };
    }

    private String requestPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        return requestUri.substring(request.getContextPath().length());
    }

    private void writeTooManyRequests(HttpServletResponse response, long retryAfterSeconds) throws IOException {
        ErroResposta body = new ErroResposta(
                Instant.now(),
                TOO_MANY_REQUESTS,
                "Muitas requisições",
                "Limite de tentativas excedido. Aguarde antes de tentar novamente.",
                null
        );
        response.setStatus(TOO_MANY_REQUESTS);
        response.setHeader("Retry-After", Long.toString(retryAfterSeconds));
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), body);
    }

    private record Policy(int limit, Duration window) {
    }

    private static final class Bucket {
        private final long windowStartedAt;
        private final Policy policy;
        private final AtomicInteger attempts = new AtomicInteger();

        private Bucket(long windowStartedAt, Policy policy) {
            this.windowStartedAt = windowStartedAt;
            this.policy = policy;
        }
    }
}

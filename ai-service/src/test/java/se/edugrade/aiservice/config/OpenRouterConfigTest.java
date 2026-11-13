package se.edugrade.aiservice.config;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;

class OpenRouterConfigTest {
    @Test
    void sendsOnlyOpenRouterApiKeyEvenWhenUserIsAuthenticated() throws Exception {
        var authorization = new AtomicReference<List<String>>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/chat", exchange -> {
            authorization.set(List.copyOf(exchange.getRequestHeaders().get("Authorization")));
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });
        server.start();
        try {
            var jwt = Jwt.withTokenValue("keycloak-user-token").header("alg", "RS256")
                    .subject("test-user").build();
            SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
            var client = new OpenRouterConfig().openRouterWebClient(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    "test-openrouter-key", "http://localhost:5173", "test");

            client.post().uri("/chat").bodyValue("{}").retrieve()
                    .toBodilessEntity().block(Duration.ofSeconds(5));

            assertThat(authorization.get()).containsExactly("Bearer test-openrouter-key");
        } finally {
            SecurityContextHolder.clearContext();
            server.stop(0);
        }
    }
}

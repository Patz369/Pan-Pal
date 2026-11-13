package se.edugrade.mealplanningservice.config;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SecurityConfigTest.ProbeController.class)
@Import({SecurityConfig.class, SecurityConfigTest.ProbeController.class})
class SecurityConfigTest {
    private static final String ISSUER = "http://localhost:8084/realms/meal-planner";
    private static final RSAKey KEY;
    private static final HttpServer KEYS;

    static {
        try {
            KEY = new RSAKeyGenerator(2048).keyID("test-key").generate();
            KEYS = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            KEYS.createContext("/jwks", exchange -> {
                byte[] body = new JWKSet(KEY.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(body);
                }
            });
            KEYS.start();
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    @DynamicPropertySource
    static void keyLocation(DynamicPropertyRegistry properties) {
        properties.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                () -> "http://127.0.0.1:" + KEYS.getAddress().getPort() + "/jwks");
    }

    @AfterAll
    static void stopKeys() {
        KEYS.stop(0);
    }

    @Autowired
    MockMvc mvc;

    @RestController
    static class ProbeController {
        @GetMapping("/security-probe")
        String probe() {
            return "ok";
        }
    }

    private String token(String issuer, String audience, Instant expires, RSAKey key) throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key").build(),
                new JWTClaimsSet.Builder().subject("test-user").issuer(issuer)
                        .audience(List.of(audience)).issueTime(Date.from(Instant.now().minusSeconds(600)))
                        .expirationTime(Date.from(expires)).build());
        jwt.sign(new RSASSASigner(key));
        return jwt.serialize();
    }

    @Test
    void acceptsValidSignedToken() throws Exception {
        mvc.perform(get("/security-probe").header("Authorization", "Bearer " +
                        token(ISSUER, "meal-planning-service", Instant.now().plusSeconds(300), KEY)))
                .andExpect(status().isOk()).andExpect(content().string("ok"));
    }

    @Test
    void rejectsMissingToken() throws Exception {
        mvc.perform(get("/security-probe")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsWrongIssuer() throws Exception {
        mvc.perform(get("/security-probe").header("Authorization", "Bearer " +
                        token("https://other-issuer.example", "meal-planning-service", Instant.now().plusSeconds(300), KEY)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsWrongAudience() throws Exception {
        mvc.perform(get("/security-probe").header("Authorization", "Bearer " +
                        token(ISSUER, "other-service", Instant.now().plusSeconds(300), KEY)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        mvc.perform(get("/security-probe").header("Authorization", "Bearer " +
                        token(ISSUER, "meal-planning-service", Instant.now().minusSeconds(120), KEY)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsWrongSignature() throws Exception {
        RSAKey otherKey = new RSAKeyGenerator(2048).generate();
        mvc.perform(get("/security-probe").header("Authorization", "Bearer " +
                        token(ISSUER, "meal-planning-service", Instant.now().plusSeconds(300), otherKey)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsFrontendPreflightWithoutToken() throws Exception {
        mvc.perform(options("/security-probe").header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void rejectsOtherOrigins() throws Exception {
        mvc.perform(options("/security-probe").header("Origin", "https://other.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}


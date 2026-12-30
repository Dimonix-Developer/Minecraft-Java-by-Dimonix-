package dev.dimonix.minecraftjava;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Minimal prototype activation service for Dimonix's own game.
 * Codes are one-time and held in memory; use a persistent database and HTTPS
 * reverse proxy before any public deployment.
 */
public final class ActivationServer {
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> unusedCodes = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String adminToken = System.getenv("DIMONIX_ADMIN_TOKEN");
        if (adminToken == null || adminToken.isBlank()) {
            throw new IllegalStateException("Set DIMONIX_ADMIN_TOKEN before starting the activation server.");
        }
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/admin/generate", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())
                    || !("Bearer " + adminToken).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
                reply(exchange, 403, "FORBIDDEN");
                return;
            }
            String code = newCode();
            unusedCodes.add(code);
            reply(exchange, 200, code);
        });
        server.createContext("/api/activate", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) {
                reply(exchange, 405, "METHOD_NOT_ALLOWED");
                return;
            }
            String code = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
                    .trim().toUpperCase();
            reply(exchange, unusedCodes.remove(code) ? 200 : 403,
                    unusedCodes.contains(code) ? "INVALID" : "ACTIVE");
        });
        server.start();
        System.out.println("Dimonix activation service listening on port " + port);
    }

    private static String newCode() {
        StringBuilder code = new StringBuilder("DMX-");
        for (int i = 0; i < 4; i++) {
            if (i > 0) code.append('-');
            for (int j = 0; j < 4; j++) code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
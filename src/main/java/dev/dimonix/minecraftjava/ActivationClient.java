package dev.dimonix.minecraftjava;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class ActivationClient {
    private ActivationClient() {}

    public static boolean activate(String code) throws Exception {
        String baseUrl = System.getProperty("dimonix.activation.url",
                System.getenv().getOrDefault("DIMONIX_ACTIVATION_URL", ""));
        if (baseUrl.isBlank()) throw new IllegalStateException("Activation server URL is not configured.");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl.replaceAll("/+$", "") + "/api/activate"))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "text/plain; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(code.trim()))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200 && "ACTIVE".equals(response.body().trim());
    }
}
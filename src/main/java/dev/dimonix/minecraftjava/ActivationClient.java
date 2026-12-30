package dev.dimonix.minecraftjava;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ActivationClient {
    private static final String API = "https://dimonix-server-minecraft.onrender.com";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    private ActivationClient() {}

    public static boolean hasLicense(String idToken, String game) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API + "/api/me"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + idToken)
                .GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("Не удалось проверить лицензию (" + response.statusCode() + ").");
        return response.body().contains("\\"game\\":\\"" + game + "\\"");
    }

    public static boolean hasLicense(String idToken, String game) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API + "/api/me"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + idToken)
                .GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("Не удалось проверить лицензию (" + response.statusCode() + ").");
        return response.body().contains("\"game\":\"" + game + "\"");
    }

    public static boolean activate(String idToken, String code, String game) throws Exception {
        if (idToken == null || idToken.isBlank()) throw new IllegalStateException("Сначала войди через Chatly ID.");
        String cleanCode = code == null ? "" : code.trim();
        if (!cleanCode.matches("(\\d{15}|\\d{25})")) throw new IllegalArgumentException("Код должен содержать 15 или 25 цифр.");
        String body = "{\"code\":\"" + cleanCode + "\",\"game\":\"" + game + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API + "/api/activate"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + idToken)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) return true;
        Matcher matcher = Pattern.compile("\"error\"\\s*:\\s*\"([^\"]*)\"").matcher(response.body());
        String message = matcher.find() ? matcher.group(1) : "Сервер отклонил активацию (" + response.statusCode() + ").";
        throw new IOException(message);
    }
}

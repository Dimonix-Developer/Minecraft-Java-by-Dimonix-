package dev.dimonix.minecraftjava;

import javax.swing.*;
import java.awt.*;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DeviceAuthClient {
    private static final String API = "https://dimonix-server-minecraft.onrender.com";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    private DeviceAuthClient() {}

    public static String signIn(Component parent) throws Exception {
        HttpRequest startRequest = HttpRequest.newBuilder()
                .uri(URI.create(API + "/api/device/start"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        HttpResponse<String> startResponse = HTTP.send(startRequest, HttpResponse.BodyHandlers.ofString());
        if (startResponse.statusCode() != 200) throw new IOException(errorMessage(startResponse.body()));

        String sessionId = jsonString(startResponse.body(), "sessionId");
        String deviceSecret = jsonString(startResponse.body(), "deviceSecret");
        String userCode = jsonString(startResponse.body(), "userCode");
        String verificationUrl = jsonString(startResponse.body(), "verificationUrl");
        if (sessionId == null || deviceSecret == null || userCode == null || verificationUrl == null)
            throw new IOException("Сервер вернул неполные данные входа.");

        if (!Desktop.isDesktopSupported()) throw new IOException("На этом компьютере нельзя открыть браузер автоматически.");
        Desktop.getDesktop().browse(URI.create(verificationUrl));
        JOptionPane.showMessageDialog(parent,
                "В браузере откроется Dimonix Store. Войди через Chatly ID и подтверди запрос.\n\n"
                + "Сверь код на обоих экранах:\n" + userCode + "\n\n"
                + "Не подтверждай запрос, если код не совпадает.",
                "Вход через Chatly ID", JOptionPane.INFORMATION_MESSAGE);

        for (int attempt = 0; attempt < 100; attempt++) {
            Thread.sleep(3000);
            String body = "{\"sessionId\":\"" + sessionId + "\",\"deviceSecret\":\"" + deviceSecret + "\"}";
            HttpRequest pollRequest = HttpRequest.newBuilder()
                    .uri(URI.create(API + "/api/device/poll"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> pollResponse = HTTP.send(pollRequest, HttpResponse.BodyHandlers.ofString());
            if (pollResponse.statusCode() != 200) throw new IOException(errorMessage(pollResponse.body()));
            String status = jsonString(pollResponse.body(), "status");
            if ("approved".equals(status)) {
                String token = jsonString(pollResponse.body(), "idToken");
                if (token == null || token.isBlank()) throw new IOException("Сервер не вернул токен Chatly ID.");
                return token;
            }
        }
        throw new IOException("Время ожидания входа истекло. Запусти игру и попробуй снова.");
    }

    private static String jsonString(String json, String key) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(json);
        if (!matcher.find()) return null;
        return matcher.group(1).replace("\\n", "\n").replace("\\r", "\r").replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String errorMessage(String json) {
        String message = jsonString(json, "error");
        return message == null ? "Ошибка сервера активации." : message;
    }
}

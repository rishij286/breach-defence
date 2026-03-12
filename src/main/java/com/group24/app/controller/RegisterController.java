package com.group24.app.controller;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.RegisterView;

import javafx.application.Platform;

public class RegisterController {

    private static final String REGISTER_ENDPOINT = "http://localhost:8080/api/auth/register";
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PASSWORD_PATTERN =
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{8,128}$");

    private final RegisterView view;
    private final SceneNavigator navigator;
    private final HttpClient httpClient;

    public RegisterController(RegisterView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        this.httpClient = HttpClient.newHttpClient();
        bindActions();
    }

    private void bindActions() {
        view.getRegisterButton().setOnAction(event -> handleRegister());
        view.getBackToLoginButton().setOnAction(event -> navigator.goTo(SceneType.LOGIN));
    }

    private void handleRegister() {
        view.clearStatus();

        String username = view.getUsername().trim();
        String email = view.getEmail().trim();
        String password = view.getPassword();
        String confirmPassword = view.getConfirmPassword();

        if (username.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            view.showError("Username, email, and password are required.");
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            view.showError("Please enter a valid email address.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            view.showError("Passwords do not match.");
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            view.showError("Password must include: upper, lower, numbers");
            return;
        }

        view.showInfo("Creating account...");
        view.getRegisterButton().setDisable(true);
        sendRegisterRequest(username, email, password);
    }

    private void sendRegisterRequest(String username, String email, String password) {
        String jsonBody = toJson(username, email, password);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(REGISTER_ENDPOINT))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        CompletableFuture
            .supplyAsync(() -> doRegisterCall(request))
            .thenAccept(response -> Platform.runLater(() -> handleRegisterResponse(response)))
            .exceptionally(error -> {
                Platform.runLater(() -> {
                    view.getRegisterButton().setDisable(false);
                    view.showError("Could not reach backend. Start Spring server on localhost:8080.");
                });
                return null;
            });
    }

    private HttpResponse<String> doRegisterCall(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Register request interrupted", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Register request failed", exception);
        }
    }

    private void handleRegisterResponse(HttpResponse<String> response) {
        view.getRegisterButton().setDisable(false);

        int statusCode = response.statusCode();
        String message = extractMessage(response.body());

        if (statusCode == 201) {
            view.showInfo(message.isBlank() ? "Account created. Please log in." : message);
            navigator.goTo(SceneType.LOGIN);
            return;
        }

        if (statusCode == 409) {
            view.showError(message.isBlank() ? "Username or email already exists." : message);
            return;
        }

        if (statusCode == 400) {
            view.showError(message.isBlank() ? "Validation failed. Check your input values." : message);
            return;
        }

        view.showError(
            message.isBlank()
                ? "Registration failed. HTTP " + statusCode
                : message
        );
    }

    private String toJson(String username, String email, String password) {
        return "{"
            + "\"username\":\"" + escapeJson(username) + "\","
            + "\"email\":\"" + escapeJson(email) + "\","
            + "\"password\":\"" + escapeJson(password) + "\""
            + "}";
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String extractMessage(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }
        String key = "\"message\"";
        int keyIndex = body.indexOf(key);
        if (keyIndex < 0) {
            return "";
        }
        int firstQuote = body.indexOf('"', keyIndex + key.length());
        if (firstQuote < 0) {
            return "";
        }
        int secondQuote = body.indexOf('"', firstQuote + 1);
        if (secondQuote < 0) {
            return "";
        }
        return body.substring(firstQuote + 1, secondQuote);
    }
}

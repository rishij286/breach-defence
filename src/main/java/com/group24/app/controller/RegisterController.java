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

<<<<<<< HEAD
public class RegisterController {

    private static final String REGISTER_ENDPOINT = "http://localhost:8080/api/auth/register";
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
=======
/**
 * Controller for the Registration view.
 * <p>
 * Manages user registration, including input validation (username, email, password) and communication with the backend registration endpoint.
 * Handles both synchronous validation and asynchronous HTTP requests in a non-blocking manner.
 * </p>
 *
 * @version 1.0
 */
public class RegisterController {

    /** Endpoint URL for the registration API */
    private static final String REGISTER_ENDPOINT = "http://localhost:8080/api/auth/register";
    /** Regex pattern for validating email addresses */
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    /** Regex pattern for enforcing strong password requirements: uppercase, lowercase, digits, special chars, 8-128 length */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    private static final Pattern PASSWORD_PATTERN =
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{8,128}$");

    private final RegisterView view;
    private final SceneNavigator navigator;
    private final HttpClient httpClient;

<<<<<<< HEAD
=======
    /**
     * Creates a new RegisterController and binds view actions.
     *
     * @param view the Registration view to control
     * @param navigator the scene navigator for handling transitions
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    public RegisterController(RegisterView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        this.httpClient = HttpClient.newHttpClient();
        bindActions();
    }

<<<<<<< HEAD
=======
    /**
     * Binds button actions in the registration view.
     * <p>
     * Associates the register button with the handleRegister method and the back button with navigation to the login scene.
     * </p>
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    private void bindActions() {
        view.getRegisterButton().setOnAction(event -> handleRegister());
        view.getBackToLoginButton().setOnAction(event -> navigator.goTo(SceneType.LOGIN));
    }

<<<<<<< HEAD
=======
    /**
     * Handles registration button action.
     * <p>
     * Validates all input fields (username, email, password confirmation, password strength), displays error messages if validation fails,
     * and sends a registration request to the backend if all validations pass.
     * </p>
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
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

<<<<<<< HEAD
=======
    /**
     * Sends an HTTP POST request to register a new user.
     * <p>
     * Executes the request asynchronously to avoid blocking the JavaFX UI thread.
     * On completion or error, uses Platform.runLater to update the UI safely.
     * </p>
     *
     * @param username the username for the new account
     * @param email the email address for the new account
     * @param password the password for the new account
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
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

<<<<<<< HEAD
=======
    /**
     * Performs the actual HTTP registration call.
     *
     * @param request the HttpRequest to send
     * @return the HttpResponse containing the server's response
     * @throws IllegalStateException if the request is interrupted or fails
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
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

<<<<<<< HEAD
=======
    /**
     * Handles the server response from a registration request.
     * <p>
     * Processes different HTTP status codes (201, 409, 400) and displays appropriate messages to the user.
     * Re-enables the register button after handling the response.
     * </p>
     *
     * @param response the HttpResponse from the registration endpoint
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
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

<<<<<<< HEAD
=======
    /**
     * Converts registration data to JSON format.
     *
     * @param username the username
     * @param email the email address
     * @param password the password
     * @return a JSON string containing the registration data
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    private String toJson(String username, String email, String password) {
        return "{"
            + "\"username\":\"" + escapeJson(username) + "\","
            + "\"email\":\"" + escapeJson(email) + "\","
            + "\"password\":\"" + escapeJson(password) + "\""
            + "}";
    }

<<<<<<< HEAD
=======
    /**
     * Escapes special characters in JSON strings.
     *
     * @param value the string to escape
     * @return the properly escaped JSON string
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

<<<<<<< HEAD
=======
    /**
     * Extracts the 'message' field from a JSON response.
     *
     * @param body the JSON response body
     * @return the extracted message, or an empty string if not found
     */
>>>>>>> 0f4cec464a9a22e9857678caa1f61303f9dd0d5d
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

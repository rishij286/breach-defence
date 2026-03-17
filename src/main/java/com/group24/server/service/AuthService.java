package com.group24.server.service;

import com.group24.server.dto.AuthResponse;
import com.group24.server.dto.LoginRequest;
import com.group24.server.dto.RegisterRequest;
import com.group24.server.model.Player;
import com.group24.server.repository.PlayerRepository;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    private final PlayerRepository playerRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final String jwtSecret;
    private final long jwtExpirationSeconds;
    private final Map<String, FailedLoginState> failedLogins = new ConcurrentHashMap<>();

    public AuthService(
        PlayerRepository playerRepository,
        @Value("${app.security.jwt.secret:local-dev-secret-change-me}") String jwtSecret,
        @Value("${app.security.jwt.expiration-seconds:3600}") long jwtExpirationSeconds
    ) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.jwtSecret = jwtSecret;
        this.jwtExpirationSeconds = jwtExpirationSeconds;
    }

    @Transactional
    public String register(RegisterRequest request) {
        String normalizedUsername = normalizeUsername(request.getUsername());
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (playerRepository.existsByUsername(normalizedUsername)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (playerRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        Player player = new Player();
        player.setUsername(normalizedUsername);
        player.setEmail(normalizedEmail);
        player.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        playerRepository.save(player);
        return "Player account created successfully";
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String rawIdentifier = request.getUsernameOrEmail();
        String identifier = normalizeIdentifier(rawIdentifier);
        ensureNotLocked(identifier);

        Optional<Player> playerOptional = findByIdentifier(identifier);
        if (playerOptional.isEmpty()) {
            recordFailure(identifier);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        Player player = playerOptional.get();
        if (!player.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Player account is disabled");
        }

        if (!passwordEncoder.matches(request.getPassword(), player.getPasswordHash())) {
            recordFailure(identifier);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        failedLogins.remove(identifier);
        player.markLogin();
        playerRepository.save(player);

        String token = createJwtToken(player);
        return new AuthResponse(
            token,
            player.getId(),
            player.getUsername(),
            player.getCoins(),
            player.getRank(),
            player.getGamesPlayed(),
            player.getGamesWon()
        );
    }

    private Optional<Player> findByIdentifier(String identifier) {
        if (identifier.contains("@")) {
            return playerRepository.findByEmail(identifier);
        }
        return playerRepository.findByUsername(identifier);
    }

    private String normalizeUsername(String username) {
        return username == null ? "" : username.trim();
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String normalizeIdentifier(String identifier) {
        String normalized = identifier == null ? "" : identifier.trim();
        return normalized.contains("@") ? normalized.toLowerCase() : normalized;
    }

    private void ensureNotLocked(String identifier) {
        FailedLoginState state = failedLogins.get(identifier);
        if (state == null || state.lockedUntil == null) {
            return;
        }
        if (Instant.now().isBefore(state.lockedUntil)) {
            throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "Too many failed login attempts. Try again later."
            );
        }
        failedLogins.remove(identifier);
    }

    private void recordFailure(String identifier) {
        FailedLoginState state = failedLogins.computeIfAbsent(identifier, key -> new FailedLoginState());
        state.failures++;
        if (state.failures >= MAX_FAILED_ATTEMPTS) {
            state.failures = 0;
            state.lockedUntil = Instant.now().plus(LOCK_DURATION);
        }
    }

    private String createJwtToken(Player player) {
        try {
            long nowSeconds = Instant.now().getEpochSecond();
            long expSeconds = nowSeconds + jwtExpirationSeconds;

            String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
            String payloadJson =
                "{\"sub\":\"" + escape(player.getId().toString()) +
                "\",\"username\":\"" + escape(player.getUsername()) +
                "\",\"iat\":" + nowSeconds +
                ",\"exp\":" + expSeconds + "}";

            String header = base64Url(headerJson.getBytes(StandardCharsets.UTF_8));
            String payload = base64Url(payloadJson.getBytes(StandardCharsets.UTF_8));
            String signature = sign(header + "." + payload);

            return header + "." + payload + "." + signature;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate token");
        }
    }

    private String sign(String content) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKey);
        byte[] signature = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        return base64Url(signature);
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static final class FailedLoginState {
        private int failures;
        private Instant lockedUntil;
    }
}

package com.group24.app.game;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Loads the mission typing word pool from the bundled JSON resource.
 */
public final class MissionWordPool {

    private static final String RESOURCE = "/com/group24/app/data/mission_words.json";

    private static final List<String> FALLBACK = List.of(
        "firewall", "encryption", "protocol", "malware", "phishing", "database", "packet", "cipher",
        "exploit", "sandbox", "security", "identity", "network", "intrusion", "checksum", "gateway"
    );

    private MissionWordPool() {
    }

    /**
     * Returns words from the bundled {@code mission_words.json} resource, or {@link #fallback()} if missing or invalid.
     */
    public static List<String> loadStandardPool() {
        try (InputStream in = MissionWordPool.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                return fallback();
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            List<String> words = parseWordsJson(json);
            return words.isEmpty() ? fallback() : List.copyOf(words);
        } catch (IOException e) {
            return fallback();
        }
    }

    static List<String> parseWordsJson(String json) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        JsonNode arr = root.get("words");
        if (arr == null || !arr.isArray()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (JsonNode n : arr) {
            if (n.isTextual()) {
                String w = n.asText().trim();
                if (!w.isEmpty()) {
                    out.add(w);
                }
            }
        }
        return out;
    }

    public static List<String> fallback() {
        return FALLBACK;
    }
}

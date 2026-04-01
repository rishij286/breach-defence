package com.group24.app.game;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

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
        int key = json.indexOf("\"words\"");
        if (key < 0) {
            return List.of();
        }
        int start = json.indexOf('[', key);
        if (start < 0) {
            throw new IOException("Invalid mission_words.json: missing words array");
        }
        int end = findArrayEnd(json, start);
        if (end < 0) {
            throw new IOException("Invalid mission_words.json: unterminated words array");
        }

        List<String> out = new ArrayList<>();
        int i = start + 1;
        while (i < end) {
            char c = json.charAt(i);
            if (Character.isWhitespace(c) || c == ',') {
                i++;
                continue;
            }

            if (c != '"') {
                i++;
                continue;
            }

            StringBuilder sb = new StringBuilder();
            i++;
            boolean escaped = false;
            while (i < end) {
                char ch = json.charAt(i++);
                if (escaped) {
                    sb.append(unescapeJsonChar(ch));
                    escaped = false;
                    continue;
                }
                if (ch == '\\') {
                    escaped = true;
                    continue;
                }
                if (ch == '"') {
                    break;
                }
                sb.append(ch);
            }

            String w = sb.toString().trim();
            if (!w.isEmpty()) {
                out.add(w);
            }
        }
        return out;
    }

    private static int findArrayEnd(String json, int start) {
        boolean inString = false;
        boolean escaped = false;
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (ch == '\\') {
                    escaped = true;
                } else if (ch == '"') {
                    inString = false;
                }
                continue;
            }

            if (ch == '"') {
                inString = true;
                continue;
            }
            if (ch == '[') {
                depth++;
                continue;
            }
            if (ch == ']') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static char unescapeJsonChar(char ch) {
        return switch (ch) {
            case '"' -> '"';
            case '\\' -> '\\';
            case '/' -> '/';
            case 'b' -> '\b';
            case 'f' -> '\f';
            case 'n' -> '\n';
            case 'r' -> '\r';
            case 't' -> '\t';
            default -> ch;
        };
    }

    public static List<String> fallback() {
        return FALLBACK;
    }
}

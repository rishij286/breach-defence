/**
 * Loads the mission typing word pool from the bundled JSON resource.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Rishi Jogia
 */
package com.group24.app.game;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public final class MissionWordPool {

    private static final String RESOURCE = "/com/group24/app/data/mission_words.json";

    private static final List<String> FALLBACK = List.of(
        "firewall", "encryption", "protocol", "malware", "phishing", "database", "packet", "cipher",
        "exploit", "sandbox", "security", "identity", "network", "intrusion", "checksum", "gateway"
    );

    private MissionWordPool() {
    }

    /**
     * Returns words from the bundled mission_words.json resource or fallback list.
     *
     * @return immutable list of mission words for the standard story mode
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

    /**
     * Parses words array from JSON mission_words data.
     * This method was implemented with assistance from Claude Haiku 4.5
     *
     * @param json JSON string to parse
     * @return immutable list of parsed words
     * @throws IOException when JSON format is invalid
     */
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

    /**
     * Finds the closing bracket for a JSON array starting at the given position.
     *
     * @param json JSON string to search
     * @param start position of opening bracket
     * @return position of closing bracket, or -1 if not found
     */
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

    /**
     * Converts a JSON escape sequence character to its actual character.
     *
     * @param ch escaped character code
     * @return the unescaped character
     */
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

    /**
     * Returns the fallback word list used when the JSON resource is unavailable.
     *
     * @return immutable fallback word list
     */
    public static List<String> fallback() {
        return FALLBACK;
    }
}

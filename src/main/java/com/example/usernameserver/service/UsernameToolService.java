package com.example.usernameserver.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Exposes username management tools to the LLM via MCP.
 * Each @Tool method becomes a callable tool the client can discover and invoke.
 */
@Service
public class UsernameToolService {

    private static final Logger log = LoggerFactory.getLogger(UsernameToolService.class);
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 20;
    private static final Pattern PROHIBITED_CHARS = Pattern.compile("[^a-zA-Z0-9_]");
    private static final Set<String> RESERVED_NAMES = Set.of(
            "admin", "root", "system", "moderator", "superuser",
            "administrator", "support", "helpdesk", "null", "undefined"
    );

    private final UsernameAvailabilityChecker availabilityChecker;

    public UsernameToolService(UsernameAvailabilityChecker availabilityChecker) {
        this.availabilityChecker = availabilityChecker;
    }

    // ── Tool 1: Validate username against rules ──

    @Tool(description = "Validates a username against rules: 3-20 characters, "
            + "only alphanumeric and underscores allowed, must not be a system-reserved name. "
            + "Returns a JSON object with 'valid' boolean and 'reason' string.")
    public Map<String, Object> validate_username_rules(
            @ToolParam(description = "The username string to validate") String username) {

        log.info("Validating username rules for '{}'", username);

        if (username == null || username.isBlank()) {
            return result(false, "Username cannot be empty.");
        }
        if (username.length() < MIN_LENGTH || username.length() > MAX_LENGTH) {
            return result(false, "Username must be between " + MIN_LENGTH
                    + " and " + MAX_LENGTH + " characters. Got " + username.length() + ".");
        }
        if (PROHIBITED_CHARS.matcher(username).find()) {
            return result(false, "Username contains prohibited characters. "
                    + "Only letters, digits, and underscores are allowed.");
        }
        if (RESERVED_NAMES.contains(username.toLowerCase())) {
            return result(false, "'" + username + "' is a system-reserved name.");
        }
        return result(true, "Username '" + username + "' passes all validation rules.");
    }

    // ── Tool 2: Check if a username already exists ──

    @Tool(description = "Checks whether a username is already taken in the database. "
            + "Returns a JSON object with 'username', 'exists' boolean, and 'message'.")
    public Map<String, Object> check_username_exists(
            @ToolParam(description = "The username to look up") String username) {

        log.info("Checking existence for '{}'", username);
        if (username == null || username.isBlank()) {
            return Map.of("username", "", "exists", false, "message", "Username cannot be empty.");
        }
        boolean exists = availabilityChecker.exists(username);
        return Map.of(
                "username", username,
                "exists", exists,
                "message", exists
                        ? "'" + username + "' is already taken."
                        : "'" + username + "' is available."
        );
    }

    // ── Tool 3: Get contextual keywords for username suggestions ──

    @Tool(description = "Returns a list of creative prefixes/suffixes based on a user interest "
            + "category. Supported categories: gaming, tech, music, art, sports, science. "
            + "Returns a JSON object with 'category' and 'keywords' list.")
    public Map<String, Object> get_contextual_keywords(
            @ToolParam(description = "Interest category, e.g. 'gaming', 'tech', 'music'") String category) {

        if (category == null || category.isBlank()) {
            category = "general";
        }
        log.info("Getting contextual keywords for category '{}'", category);

        Map<String, List<String>> keywordMap = Map.of(
                "gaming",  List.of("Pro", "Slayer", "Ninja", "Blaze", "Shadow", "Storm"),
                "tech",    List.of("Dev", "Code", "Byte", "Pixel", "Cyber", "Logic"),
                "music",   List.of("Beat", "Rhythm", "Melody", "Vibe", "Echo", "Tune"),
                "art",     List.of("Canvas", "Sketch", "Palette", "Ink", "Muse", "Hue"),
                "sports",  List.of("Ace", "Striker", "Champ", "Rush", "Blitz", "Titan"),
                "science", List.of("Quantum", "Nova", "Atom", "Helix", "Flux", "Orbit")
        );

        List<String> keywords = keywordMap.getOrDefault(
                category.toLowerCase(),
                List.of("X", "Star", "Neo", "Max", "Alpha", "Zen")
        );

        return Map.of("category", category, "keywords", keywords);
    }

    // ── Tool 4: Batch-check a list of usernames for availability ──

    @Tool(description = "Accepts a list of usernames and returns which are available and which "
            + "are taken. High-efficiency batch operation. Returns a JSON object with "
            + "'available' list and 'taken' list.")
    public Map<String, Object> check_usernames_batch(
            @ToolParam(description = "List of usernames to check") List<String> usernames) {

        if (usernames == null || usernames.isEmpty()) {
            return Map.of("available", List.of(), "taken", List.of());
        }
        log.info("Batch checking {} usernames", usernames.size());

        Map<String, Boolean> availability = availabilityChecker.checkAvailability(usernames);
        List<String> available = new ArrayList<>();
        List<String> taken = new ArrayList<>();

        availability.forEach((name, isAvailable) -> {
            if (isAvailable) available.add(name);
            else taken.add(name);
        });

        log.info("Batch result: {} available, {} taken", available.size(), taken.size());
        return Map.of("available", available, "taken", taken);
    }

    private Map<String, Object> result(boolean valid, String reason) {
        return Map.of("valid", valid, "reason", reason);
    }
}

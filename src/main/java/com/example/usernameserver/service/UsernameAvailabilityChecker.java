package com.example.usernameserver.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demo availability checker using an in-memory set.
 * Mirrors ns-policy-mcp's UsernameAvailabilityChecker pattern.
 */
@Service
public class UsernameAvailabilityChecker {

    private final Set<String> takenUsernames = ConcurrentHashMap.newKeySet();

    public UsernameAvailabilityChecker() {
        takenUsernames.addAll(List.of(
                "john_doe", "jane_smith", "coolcoder", "darknight",
                "techguru", "gamerpro", "shadowx", "pixelmaster",
                "byteboss", "codewarrior", "neonblaze", "stormrider"
        ));
    }

    public boolean exists(String username) {
        return takenUsernames.contains(username.toLowerCase());
    }

    public Map<String, Boolean> checkAvailability(List<String> usernames) {
        Map<String, Boolean> result = new LinkedHashMap<>();
        for (String u : usernames) {
            result.put(u, !exists(u));
        }
        return result;
    }
}

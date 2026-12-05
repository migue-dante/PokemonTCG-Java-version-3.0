package com.pokemonJavaTCG.util;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    public static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

    public static boolean isPlayerNameEntered(String name, String placeholder) {
        return hasText(name) && !name.trim().isEmpty() && !name.trim().equals(placeholder);
    }
}

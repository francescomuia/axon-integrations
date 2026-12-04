package com.fmuiapps.axon.integrations.domain.model.gitlab;

public enum Visibility {
    PUBLIC,
    INTERNAL,
    PRIVATE;

    public static Visibility fromString(String value) {
        if (value == null) return PRIVATE;
        return switch (value.toLowerCase()) {
            case "public" -> PUBLIC;
            case "internal" -> INTERNAL;
            default -> PRIVATE;
        };
    }
}

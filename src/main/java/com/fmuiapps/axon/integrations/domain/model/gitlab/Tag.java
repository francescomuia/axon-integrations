package com.fmuiapps.axon.integrations.domain.model.gitlab;

import java.time.Instant;
import java.util.Objects;

public record Tag(
    String name,
    String message,
    String targetSha,
    boolean isProtected,
    Instant createdAt,
    CommitSummary commit
) {
    // Validazione difensiva del Dominio
    public Tag {
        Objects.requireNonNull(name, "Il nome del tag non può essere nullo");
        Objects.requireNonNull(targetSha, "Il target SHA non può essere nullo");
    }

}

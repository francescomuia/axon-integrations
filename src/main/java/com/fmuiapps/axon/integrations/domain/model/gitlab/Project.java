package com.fmuiapps.axon.integrations.domain.model.gitlab;

import java.net.URI;
import java.time.Instant;
import java.util.Objects;

public record Project(
    Long id,
    String name,
    String fullPath,
    String description,
    URI webUrl,
    String sshUrl,
    URI httpUrl,
    Visibility visibility,
    boolean isArchived,
    String namespace,
    Instant createdAt,
    Instant lastActivityAt
) {
    // Validazione opzionale nel costruttore compatto per proteggere gli invarianti di business
    public Project {
        Objects.requireNonNull(id, "L'ID del progetto non può essere nullo");
        Objects.requireNonNull(name, "Il nome del progetto non può essere nullo");
        Objects.requireNonNull(fullPath, "Il percorso completo non può essere nullo");
    }

    // Un metodo di dominio d'esempio (logica di business)
    public boolean isActive() {
        return !isArchived;
    }
}

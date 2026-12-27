package com.beedigital.product.exception;

import java.time.Instant;
import java.util.Map;

// Format unique de toutes les réponses d'erreur du service.
// Il ne contient que ce que le client a besoin de savoir : jamais de détail technique.
public record ApiError(
        int status,
        String message,
        Instant timestamp,
        Map<String, String> details     // erreurs par champ (validation), sinon null
) {
}

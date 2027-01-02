package rag.api.clt.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record Document(
        UUID id,
        String title,
        String documentType,
        String sourceUrl,
        LocalDate collectedAt
) {
}

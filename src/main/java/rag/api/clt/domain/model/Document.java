package rag.api.clt.domain.model;

import java.time.LocalDate;

public record Document(
        String title,
        String documentType,
        String sourceUrl,
        LocalDate collectedAt
) {
}

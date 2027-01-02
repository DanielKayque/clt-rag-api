package rag.api.clt.features.command.document;

import java.time.LocalDate;

public record DocumentRequestCommand(
        String title,
        String documentType,
        String sourceUrl,
        LocalDate collectedAt
) {
}

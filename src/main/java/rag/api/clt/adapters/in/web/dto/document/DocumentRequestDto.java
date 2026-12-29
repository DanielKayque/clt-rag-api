package rag.api.clt.adapters.in.web.dto.document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DocumentRequestDto(
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Document type is required")
        String documentType,
        @NotBlank(message = "Source URL is required")
        String sourceUrl,
        @NotNull(message = "Collected at is required")
        LocalDate collectedAt
) {
}

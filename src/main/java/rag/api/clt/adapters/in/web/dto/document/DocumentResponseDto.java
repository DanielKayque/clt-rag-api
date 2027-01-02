package rag.api.clt.adapters.in.web.dto.document;

import java.util.UUID;

public record DocumentResponseDto(
        UUID id,
        String title,
        String documentType
) {
}

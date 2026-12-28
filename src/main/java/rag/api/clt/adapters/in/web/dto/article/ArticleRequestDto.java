package rag.api.clt.adapters.in.web.dto.article;

import jakarta.validation.constraints.NotBlank;

public record ArticleRequestDto(
        @NotBlank(message = "Text is required")
        String text
) {
}

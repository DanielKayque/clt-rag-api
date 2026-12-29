package rag.api.clt.adapters.in.web.dto.question;

import jakarta.validation.constraints.NotBlank;

public record QuestionRequestDto(
        @NotBlank(message = "Question is required")
        String question
) {
}

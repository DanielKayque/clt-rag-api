package rag.api.clt.adapters.in.web.dto.question;

import java.util.List;

public record QuestionResponseDto(
        String answer,
        List<String> sources
) {
}

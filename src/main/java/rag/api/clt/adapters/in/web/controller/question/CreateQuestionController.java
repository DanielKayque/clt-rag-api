package rag.api.clt.adapters.in.web.controller.question;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import rag.api.clt.adapters.in.web.dto.question.QuestionRequestDto;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.features.command.question.QuestionRequestCommand;
import rag.api.clt.features.usecase.question.CreateQuestionUseCase;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CreateQuestionController {

    private final CreateQuestionUseCase useCase;

    @PostMapping("/questions")
    public List<ArticleChunk> create(@Valid @RequestBody QuestionRequestDto dto) {
        var command = new QuestionRequestCommand(dto.question());

        return useCase.execute(command);
    }
}

package rag.api.clt.adapters.in.web.controller.question;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import rag.api.clt.adapters.in.web.dto.question.QuestionRequestDto;
import rag.api.clt.adapters.in.web.dto.question.QuestionResponseDto;
import rag.api.clt.domain.model.Answer;
import rag.api.clt.features.command.question.QuestionRequestCommand;
import rag.api.clt.features.usecase.question.CreateQuestionUseCase;

@RestController
@RequiredArgsConstructor
public class CreateQuestionController {

    private final CreateQuestionUseCase useCase;

    @PostMapping("/questions")
    public QuestionResponseDto create(@Valid @RequestBody QuestionRequestDto dto) {
        var command = new QuestionRequestCommand(dto.question());
        Answer result = useCase.execute(command);

        return new QuestionResponseDto(result.text(), result.sources());
    }
}

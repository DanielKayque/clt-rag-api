package rag.api.clt.adapters.in.web.controller.article;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rag.api.clt.adapters.in.web.dto.article.ArticleRequestDto;
import rag.api.clt.features.command.article.ArticleRequestCommand;
import rag.api.clt.features.usecase.article.IndexArticleUseCase;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class IndexArticleController {

    private final IndexArticleUseCase useCase;

    @PostMapping
    @RequestMapping("/documents/{documentId}/articles")
    @ResponseStatus(HttpStatus.CREATED)
    public void index(
            @PathVariable UUID documentId,
            @Valid @RequestBody ArticleRequestDto dto
    ) {
        var command = new ArticleRequestCommand(documentId, dto.text());

        useCase.execute(command);
    }
}

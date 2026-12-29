package rag.api.clt.adapters.in.web.controller.article;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rag.api.clt.features.usecase.IndexArticleUseCase;

@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
public class IndexArticleController {

    private final IndexArticleUseCase useCase;

    @PostMapping
    public void index(){
        useCase.execute();
    }

}

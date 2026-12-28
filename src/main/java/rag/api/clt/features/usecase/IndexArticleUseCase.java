package rag.api.clt.features.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rag.api.clt.domain.repository.DocumentChunkRepository;

@Service
@RequiredArgsConstructor
public class IndexArticleUseCase {

    private final DocumentChunkRepository repository;

    public void execute(){

    }
}

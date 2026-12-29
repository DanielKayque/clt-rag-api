package rag.api.clt.features.usecase.question;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;
import rag.api.clt.features.command.question.QuestionRequestCommand;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreateQuestionUseCase {

    private static final int MAX_ARTICLES = 3;

    private final EmbeddingGenerator generator;
    private final DocumentChunkRepository repository;

    public List<ArticleChunk> execute(QuestionRequestCommand command) {
        float[] embedding = generator.generate(command.question());

        return repository.findByMostSimilarEmbedding(embedding, MAX_ARTICLES);
    }
}

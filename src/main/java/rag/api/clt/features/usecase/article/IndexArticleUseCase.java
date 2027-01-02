package rag.api.clt.features.usecase.article;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import rag.api.clt.domain.ArticleChunker;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;
import rag.api.clt.features.command.article.ArticleRequestCommand;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndexArticleUseCase {

    private final DocumentChunkRepository repository;
    private final EmbeddingGenerator generator;
    private final ArticleChunker chunker = new ArticleChunker();
    private final TransactionTemplate transactionTemplate;

    public void execute(ArticleRequestCommand command) {
        List<ArticleChunk> chunks = chunker.split(command.text());

        if (chunks.isEmpty()) {
            throw new NoArticlesFoundException("No articles found in the text");
        }

        List<float[]> embeddings = chunks.stream().map(chunk -> generator.generate(chunk.content())).toList();

        transactionTemplate.executeWithoutResult(status -> {
            for (int i = 0; i < chunks.size(); i++) {
                try {
                    repository.save(command.documentId(), chunks.get(i), embeddings.get(i));
                } catch (RuntimeException ex) {
                    log.warn("Error indexing the article: {}", chunks.get(i).reference(), ex);
                    throw ex;
                }
            }
        });
    }
}

package rag.api.clt.features.usecase.article;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Transactional
    public void execute(ArticleRequestCommand command){
        List<ArticleChunk> chunks = chunker.split(command.text());

        if (chunks.isEmpty()){
            throw new NoArticlesFoundException("No articles found in the text");
        }

        for (ArticleChunk chunk : chunks) {
            try {
                float[] generated = generator.generate(chunk.content());

                repository.save(command.documentId(), chunk, generated);
            } catch (RuntimeException ex){
                log.warn("Error indexing the article: {}", chunk.reference(), ex);
                throw ex;
            }
        }
    }
}

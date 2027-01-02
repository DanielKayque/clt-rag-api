package rag.api.clt.features.usecase.article;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;
import rag.api.clt.features.command.article.ArticleRequestCommand;
import rag.api.clt.features.port.out.ai.EmbeddingGenerationException;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class IndexArticleUseCaseTest {

    private static final UUID DOCUMENT_ID = UUID.randomUUID();
    private static final ArticleChunk FIRST = new ArticleChunk("Art. 1", "Art. 1 - Primeiro.");
    private static final ArticleChunk SECOND = new ArticleChunk("Art. 2", "Art. 2 - Segundo.");
    private static final float[] FIRST_EMBEDDING = {0.1f};
    private static final float[] SECOND_EMBEDDING = {0.2f};
    private static final ArticleRequestCommand COMMAND =
            new ArticleRequestCommand(DOCUMENT_ID, FIRST.content() + "\n" + SECOND.content());

    @InjectMocks
    private IndexArticleUseCase useCase;

    @Mock
    private DocumentChunkRepository repository;

    @Mock
    private EmbeddingGenerator generator;

    @Spy
    private TransactionTemplate transactionTemplate =
            new TransactionTemplate(Mockito.mock(PlatformTransactionManager.class));

    @Test
    void shouldSaveEachArticleWithItsOwnEmbedding() {
        Mockito.when(generator.generate(FIRST.content())).thenReturn(FIRST_EMBEDDING);
        Mockito.when(generator.generate(SECOND.content())).thenReturn(SECOND_EMBEDDING);

        useCase.execute(COMMAND);

        Mockito.verify(repository).save(DOCUMENT_ID, FIRST, FIRST_EMBEDDING);
        Mockito.verify(repository).save(DOCUMENT_ID, SECOND, SECOND_EMBEDDING);
        Mockito.verifyNoMoreInteractions(repository, generator);
    }

    @Test
    void shouldRejectTextWithoutArticles() {
        ArticleRequestCommand command = new ArticleRequestCommand(DOCUMENT_ID, "Texto sem artigo");

        Assertions.assertThrows(NoArticlesFoundException.class, () -> useCase.execute(command));

        Mockito.verifyNoInteractions(repository, generator);
    }

    @Test
    void shouldStopAndRethrowWhenEmbeddingFails() {
        EmbeddingGenerationException failure = new EmbeddingGenerationException("Ollama fora do ar", null);
        Mockito.when(generator.generate(FIRST.content())).thenThrow(failure);

        EmbeddingGenerationException thrown =
                Assertions.assertThrows(EmbeddingGenerationException.class, () -> useCase.execute(COMMAND));

        Assertions.assertSame(failure, thrown);
        Mockito.verify(generator, Mockito.never()).generate(SECOND.content());
        Mockito.verifyNoInteractions(repository);
    }

    @Test
    void shouldRethrowWhenRepositoryFails() {
        RuntimeException failure = new RuntimeException("Banco fora do ar");
        Mockito.when(generator.generate(FIRST.content())).thenReturn(FIRST_EMBEDDING);
        Mockito.when(generator.generate(SECOND.content())).thenReturn(SECOND_EMBEDDING);
        Mockito.doThrow(failure).when(repository).save(DOCUMENT_ID, FIRST, FIRST_EMBEDDING);

        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> useCase.execute(COMMAND));

        Assertions.assertSame(failure, thrown);
        Mockito.verify(repository).save(DOCUMENT_ID, FIRST, FIRST_EMBEDDING);
        Mockito.verifyNoMoreInteractions(repository);
    }
}

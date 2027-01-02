package rag.api.clt.features.usecase.question;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import rag.api.clt.domain.model.Answer;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;
import rag.api.clt.features.command.question.QuestionRequestCommand;
import rag.api.clt.features.port.out.ai.AnswerGenerationException;
import rag.api.clt.features.port.out.ai.AnswerGenerator;
import rag.api.clt.features.port.out.ai.EmbeddingGenerationException;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class CreateQuestionUseCaseTest {

    private static final String NO_ANSWER = "Não encontrei base para responder.";
    private static final String QUESTION = "Posso dividir minhas férias?";
    private static final QuestionRequestCommand COMMAND = new QuestionRequestCommand(QUESTION);
    private static final float[] EMBEDDING = {0.1f};
    private static final List<ArticleChunk> ARTICLES = List.of(
            new ArticleChunk("Art. 134", "Art. 134 - As férias serão concedidas pelo empregador."),
            new ArticleChunk("Art. 135", "Art. 135 - A concessão das férias será participada."));

    @InjectMocks
    private CreateQuestionUseCase useCase;

    @Mock
    private EmbeddingGenerator embeddingGenerator;

    @Mock
    private AnswerGenerator answerGenerator;

    @Mock
    private DocumentChunkRepository repository;

    @Test
    void shouldReturnAnswerWithSourcesOfTheArticlesFound() {
        givenArticlesFound(ARTICLES);
        Mockito.when(answerGenerator.generate(Mockito.anyString())).thenReturn("Sim, em até três períodos (Art. 134).");

        Answer answer = useCase.execute(COMMAND);

        Assertions.assertEquals("Sim, em até três períodos (Art. 134).", answer.text());
        Assertions.assertEquals(List.of("Art. 134", "Art. 135"), answer.sources());
    }

    @Test
    void shouldSendQuestionAndArticlesInThePrompt() {
        givenArticlesFound(ARTICLES);
        Mockito.when(answerGenerator.generate(Mockito.anyString())).thenReturn("Sim.");

        useCase.execute(COMMAND);

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        Mockito.verify(answerGenerator).generate(prompt.capture());
        Assertions.assertTrue(prompt.getValue().contains(QUESTION));
        ARTICLES.forEach(article -> Assertions.assertTrue(prompt.getValue().contains(article.content())));
    }

    @Test
    void shouldNotCallTheModelWhenNoArticleIsFound() {
        givenArticlesFound(List.of());

        Answer answer = useCase.execute(COMMAND);

        Assertions.assertEquals(new Answer(NO_ANSWER, List.of()), answer);
        Mockito.verifyNoInteractions(answerGenerator);
    }

    @Test
    void shouldReturnNoSourcesWhenTheModelHasNoAnswer() {
        givenArticlesFound(ARTICLES);
        Mockito.when(answerGenerator.generate(Mockito.anyString()))
                .thenReturn("  " + NO_ANSWER + " Os artigos tratam de outro assunto.");

        Answer answer = useCase.execute(COMMAND);

        Assertions.assertEquals(new Answer(NO_ANSWER, List.of()), answer);
    }

    @Test
    void shouldRethrowWhenEmbeddingFails() {
        EmbeddingGenerationException failure = new EmbeddingGenerationException("Ollama fora do ar", null);
        Mockito.when(embeddingGenerator.generate(QUESTION)).thenThrow(failure);

        EmbeddingGenerationException thrown =
                Assertions.assertThrows(EmbeddingGenerationException.class, () -> useCase.execute(COMMAND));

        Assertions.assertSame(failure, thrown);
        Mockito.verifyNoInteractions(repository, answerGenerator);
    }

    @Test
    void shouldRethrowWhenAnswerGenerationFails() {
        AnswerGenerationException failure = new AnswerGenerationException("Ollama fora do ar", null);
        givenArticlesFound(ARTICLES);
        Mockito.when(answerGenerator.generate(Mockito.anyString())).thenThrow(failure);

        AnswerGenerationException thrown =
                Assertions.assertThrows(AnswerGenerationException.class, () -> useCase.execute(COMMAND));

        Assertions.assertSame(failure, thrown);
    }

    private void givenArticlesFound(List<ArticleChunk> articles) {
        Mockito.when(embeddingGenerator.generate(QUESTION)).thenReturn(EMBEDDING);
        Mockito.when(repository.findByMostSimilarEmbedding(EMBEDDING, 3)).thenReturn(articles);
    }
}

package rag.api.clt.adapters.out.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import rag.api.clt.features.port.out.ai.EmbeddingGenerationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SpringAiEmbeddingGeneratorTest {

    private final EmbeddingModel embeddingModel = mock(EmbeddingModel.class);
    private final SpringAiEmbeddingGenerator generator = new SpringAiEmbeddingGenerator(embeddingModel);

    @Test
    void shouldReturnEmbeddingFromModel() {
        float[] embedding = {0.1f, 0.2f};
        when(embeddingModel.embed("férias")).thenReturn(embedding);

        assertThat(generator.generate("férias")).isEqualTo(embedding);
    }

    @Test
    void shouldTranslateModelFailure() {
        RuntimeException cause = new RuntimeException("Ollama fora do ar");
        when(embeddingModel.embed("férias")).thenThrow(cause);

        assertThatThrownBy(() -> generator.generate("férias"))
                .isInstanceOf(EmbeddingGenerationException.class)
                .hasCause(cause);
    }
}

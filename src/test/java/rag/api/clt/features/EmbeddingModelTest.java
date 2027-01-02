package rag.api.clt.features;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import rag.api.clt.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("ollama")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class EmbeddingModelTest {

    @Autowired
    private EmbeddingModel embeddingModel;

    @Test
    void shouldGenerateEmbedding() {
        float[] embedding = embeddingModel.embed("Todo empregado terá direito a férias.");

        System.out.println("Tamanho: " + embedding.length);
        System.out.println("Primeiro número: " + embedding[0]);

        assertThat(embedding).hasSize(1024);
    }
}
package rag.api.clt.adapters.out.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;
import rag.api.clt.features.port.out.ai.EmbeddingGenerationException;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;

@Component
@RequiredArgsConstructor
public class SpringAiEmbeddingGenerator implements EmbeddingGenerator {

    private final EmbeddingModel embeddingModel;

    @Override
    public float[] generate(String text) {
        try {
            return embeddingModel.embed(text);
        } catch (RuntimeException e) {
            throw new EmbeddingGenerationException("Erro ao gerar o embedding", e);
        }
    }
}

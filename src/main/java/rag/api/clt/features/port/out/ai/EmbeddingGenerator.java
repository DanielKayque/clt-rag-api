package rag.api.clt.features.port.out.ai;

public interface EmbeddingGenerator {

    /**
     * Gera o vetor que representa o significado do texto.
     *
     * @throws EmbeddingGenerationException se o modelo falhar
     */
    float[] generate(String text);
}

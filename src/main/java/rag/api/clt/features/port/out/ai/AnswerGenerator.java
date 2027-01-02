package rag.api.clt.features.port.out.ai;

public interface AnswerGenerator {

    /**
     * Gera a resposta em texto a partir do prompt.
     *
     * @throws AnswerGenerationException se o modelo falhar ou devolver uma resposta vazia
     */
    String generate(String prompt);
}

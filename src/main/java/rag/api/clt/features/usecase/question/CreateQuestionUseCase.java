package rag.api.clt.features.usecase.question;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rag.api.clt.domain.model.Answer;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;
import rag.api.clt.features.command.question.QuestionRequestCommand;
import rag.api.clt.features.port.out.ai.AnswerGenerator;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreateQuestionUseCase {

    private static final int MAX_ARTICLES = 3;
    private static final String NO_ANSWER = "Não encontrei base para responder.";

    private final EmbeddingGenerator embeddingGenerator;
    private final AnswerGenerator answerGenerator;
    private final DocumentChunkRepository repository;
    private final PromptBuilder promptBuilder = new PromptBuilder();

    public Answer execute(QuestionRequestCommand command) {
        float[] embedding = embeddingGenerator.generate(command.question());
        List<ArticleChunk> articles = repository.findByMostSimilarEmbedding(embedding, MAX_ARTICLES);

        if (articles.isEmpty()) {
            return new Answer(NO_ANSWER, List.of());
        }

        String prompt = promptBuilder.build(command.question(), articles);
        String text = answerGenerator.generate(prompt);
        List<String> sources = articles.stream().map(ArticleChunk::reference).toList();

        if (text.strip().startsWith(NO_ANSWER)){
            return new Answer(NO_ANSWER, List.of());
        }

        return new Answer(text, sources);
    }
}

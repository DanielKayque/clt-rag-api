package rag.api.clt.adapters.out.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import rag.api.clt.features.port.out.ai.AnswerGenerationException;
import rag.api.clt.features.port.out.ai.AnswerGenerator;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringAiAnswerGenerator implements AnswerGenerator {

    private final ChatModel chatModel;

    @Override
    public String generate(String prompt) {
        String answer;

        try {
            answer = chatModel.call(prompt);
        } catch (RuntimeException e) {
            log.warn("Error generating answer", e);
            throw new AnswerGenerationException("Erro ao gerar a resposta", e);
        }

        if (answer == null || answer.isBlank()) {
            log.warn("The model returned an empty answer");
            throw new AnswerGenerationException("A IA devolveu uma resposta vazia", null);
        }

        return answer;
    }
}

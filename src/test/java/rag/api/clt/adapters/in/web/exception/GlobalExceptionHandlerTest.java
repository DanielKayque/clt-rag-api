package rag.api.clt.adapters.in.web.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import rag.api.clt.adapters.in.web.controller.article.IndexArticleController;
import rag.api.clt.domain.repository.DocumentChunkRepository;
import rag.api.clt.features.port.out.ai.EmbeddingGenerationException;
import rag.api.clt.features.port.out.ai.EmbeddingGenerator;
import rag.api.clt.features.usecase.article.IndexArticleUseCase;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private static final String DOCUMENT_ID = UUID.randomUUID().toString();

    private final DocumentChunkRepository repository = mock(DocumentChunkRepository.class);
    private final EmbeddingGenerator generator = mock(EmbeddingGenerator.class);
    private final TransactionTemplate transactionTemplate =
            new TransactionTemplate(mock(PlatformTransactionManager.class));
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new IndexArticleController(
                    new IndexArticleUseCase(repository, generator, transactionTemplate)))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void shouldReturnBadRequestWhenTextIsBlank() throws Exception {
        expectError(postArticles(DOCUMENT_ID, "{\"text\": \"\"}"), 400, "[text: Text is required]");
    }

    @Test
    void shouldReturnBadRequestWhenDocumentIdIsInvalid() throws Exception {
        expectError(postArticles("not-a-uuid", "{\"text\": \"Art. 1 - Texto\"}"), 400, "Invalid value for documentId");
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsNotJson() throws Exception {
        expectError(postArticles(DOCUMENT_ID, "{"), 400, "Request body is missing or is not valid JSON");
    }

    @Test
    void shouldReturnUnprocessableContentWhenTextHasNoArticles() throws Exception {
        expectError(postArticles(DOCUMENT_ID, "{\"text\": \"Texto sem artigo\"}"), 422, "No articles found in the text");
        verifyNoInteractions(repository, generator);
    }

    @Test
    void shouldReturnServiceUnavailableWhenEmbeddingFails() throws Exception {
        when(generator.generate(anyString())).thenThrow(new EmbeddingGenerationException("Ollama fora do ar", null));

        expectError(postArticles(DOCUMENT_ID, "{\"text\": \"Art. 1 - Texto\"}"), 503,
                "Embedding service is unavailable, try again later");
        verifyNoInteractions(repository);
    }

    private ResultActions postArticles(String documentId, String body) throws Exception {
        return mockMvc.perform(post("/documents/{documentId}/articles", documentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private static void expectError(ResultActions result, int code, String message) throws Exception {
        result.andExpect(status().is(code))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.message").value(message));
    }
}

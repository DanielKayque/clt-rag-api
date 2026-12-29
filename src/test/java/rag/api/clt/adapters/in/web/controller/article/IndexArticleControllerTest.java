package rag.api.clt.adapters.in.web.controller.article;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import rag.api.clt.features.command.article.ArticleRequestCommand;
import rag.api.clt.features.usecase.article.IndexArticleUseCase;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IndexArticleControllerTest {

    private final IndexArticleUseCase useCase = Mockito.mock(IndexArticleUseCase.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new IndexArticleController(useCase)).build();

    @Test
    void shouldSendDocumentIdAndTextToUseCase() throws Exception {
        UUID documentId = UUID.randomUUID();

        mockMvc.perform(post("/documents/{documentId}/articles", documentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Art. 1 - Primeiro.\\nArt. 2 - Segundo.\"}"))
                .andExpect(status().isCreated());

        Mockito.verify(useCase).execute(
                new ArticleRequestCommand(documentId, "Art. 1 - Primeiro.\nArt. 2 - Segundo."));
    }
}

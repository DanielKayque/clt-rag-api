package rag.api.clt.adapters.in.web.controller.document;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import rag.api.clt.adapters.in.web.exception.GlobalExceptionHandler;
import rag.api.clt.domain.model.Document;
import rag.api.clt.features.command.document.DocumentRequestCommand;
import rag.api.clt.features.usecase.document.CreateDocumentUseCase;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CreateDocumentControllerTest {

    private static final LocalDate COLLECTED_AT = LocalDate.of(2026, 12, 27);

    private final CreateDocumentUseCase useCase = Mockito.mock(CreateDocumentUseCase.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new CreateDocumentController(useCase))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void shouldCreateDocumentAndReturnItsData() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(useCase.execute(new DocumentRequestCommand("CLT", "LAW", "https://example.com/clt", COLLECTED_AT)))
                .thenReturn(new Document(id, "CLT", "LAW", "https://example.com/clt", COLLECTED_AT));

        mockMvc.perform(post("/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "CLT",
                                  "documentType": "LAW",
                                  "sourceUrl": "https://example.com/clt",
                                  "collectedAt": "2026-12-27"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("CLT"))
                .andExpect(jsonPath("$.documentType").value("LAW"));
    }

    @Test
    void shouldRejectRequestWithoutRequiredFields() throws Exception {
        mockMvc.perform(post("/documents").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("title: Title is required")))
                .andExpect(jsonPath("$.message").value(containsString("documentType: Document type is required")))
                .andExpect(jsonPath("$.message").value(containsString("sourceUrl: Source URL is required")))
                .andExpect(jsonPath("$.message").value(containsString("collectedAt: Collected at is required")));

        Mockito.verifyNoInteractions(useCase);
    }
}

package rag.api.clt.features.usecase.document;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import rag.api.clt.domain.model.Document;
import rag.api.clt.domain.repository.DocumentRepository;
import rag.api.clt.features.command.document.DocumentRequestCommand;

import java.time.LocalDate;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class CreateDocumentUseCaseTest {

    private static final DocumentRequestCommand COMMAND = new DocumentRequestCommand(
            "CLT", "LAW", "https://example.com/clt", LocalDate.of(2026, 12, 27));

    @InjectMocks
    private CreateDocumentUseCase useCase;

    @Mock
    private DocumentRepository repository;

    @Test
    void shouldSaveDocumentWithGeneratedIdAndCommandData() {
        useCase.execute(COMMAND);

        ArgumentCaptor<Document> captor = ArgumentCaptor.forClass(Document.class);
        Mockito.verify(repository).save(captor.capture());
        Document document = captor.getValue();

        Assertions.assertNotNull(document.id());
        Assertions.assertEquals(COMMAND.title(), document.title());
        Assertions.assertEquals(COMMAND.documentType(), document.documentType());
        Assertions.assertEquals(COMMAND.sourceUrl(), document.sourceUrl());
        Assertions.assertEquals(COMMAND.collectedAt(), document.collectedAt());
    }

    @Test
    void shouldReturnDocumentSavedByRepository() {
        Document saved = new Document(UUID.randomUUID(), "CLT", "LAW", "https://example.com/clt", COMMAND.collectedAt());
        Mockito.when(repository.save(Mockito.any(Document.class))).thenReturn(saved);

        Assertions.assertSame(saved, useCase.execute(COMMAND));
    }
}

package rag.api.clt.features.usecase.document;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rag.api.clt.domain.model.Document;
import rag.api.clt.domain.repository.DocumentRepository;
import rag.api.clt.features.command.document.DocumentRequestCommand;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateDocumentUseCase {

    private final DocumentRepository repository;

    public Document execute(DocumentRequestCommand command){
        var document = new Document(
                UUID.randomUUID(),
                command.title(),
                command.documentType(),
                command.sourceUrl(),
                command.collectedAt()
        );

        return repository.save(document);
    }
}

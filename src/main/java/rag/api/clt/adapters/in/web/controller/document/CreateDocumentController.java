package rag.api.clt.adapters.in.web.controller.document;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rag.api.clt.adapters.in.web.dto.document.DocumentRequestDto;
import rag.api.clt.domain.model.Document;
import rag.api.clt.features.command.document.DocumentRequestCommand;
import rag.api.clt.adapters.in.web.dto.document.DocumentResponseDto;
import rag.api.clt.features.usecase.document.CreateDocumentUseCase;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class CreateDocumentController {

    private final CreateDocumentUseCase useCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponseDto create(@Valid @RequestBody DocumentRequestDto request){
        var document = new DocumentRequestCommand(
                request.title(),
                request.documentType(),
                request.sourceUrl(),
                request.collectedAt()
        );

        Document result = useCase.execute(document);

        return new DocumentResponseDto(
                result.id(),
                result.title(),
                result.documentType()
        );
    }
}

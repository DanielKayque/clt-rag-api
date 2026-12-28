package rag.api.clt.adapters.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import rag.api.clt.domain.model.Document;
import rag.api.clt.domain.repository.DocumentRepository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DocumentRepositoryAdapter implements DocumentRepository {

    private final JdbcClient jdbcClient;

    @Override
    public UUID save(Document document) {
        return jdbcClient.sql("""
                        INSERT INTO document (title, document_type, source_url, collected_at)
                        VALUES (:title, :documentType, :sourceUrl, :collectedAt)
                        RETURNING id
                        """)
                .param("title", document.title())
                .param("documentType", document.documentType())
                .param("sourceUrl", document.sourceUrl())
                .param("collectedAt", document.collectedAt())
                .query(UUID.class)
                .single();
    }
}

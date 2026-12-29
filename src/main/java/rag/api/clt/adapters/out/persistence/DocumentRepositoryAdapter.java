package rag.api.clt.adapters.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import rag.api.clt.domain.model.Document;
import rag.api.clt.domain.repository.DocumentRepository;

@Repository
@RequiredArgsConstructor
public class DocumentRepositoryAdapter implements DocumentRepository {

    private final JdbcClient jdbcClient;

    @Override
    public Document save(Document document) {
        return jdbcClient.sql("""
                        INSERT INTO document (id, title, document_type, source_url, collected_at)
                        VALUES (:id, :title, :documentType, :sourceUrl, :collectedAt)
                        RETURNING id, title, document_type, source_url, collected_at
                        """)
                .param("id", document.id())
                .param("title", document.title())
                .param("documentType", document.documentType())
                .param("sourceUrl", document.sourceUrl())
                .param("collectedAt", document.collectedAt())
                .query(Document.class)
                .single();
    }
}

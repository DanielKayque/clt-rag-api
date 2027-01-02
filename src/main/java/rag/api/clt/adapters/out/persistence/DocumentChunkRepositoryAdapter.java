package rag.api.clt.adapters.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DocumentChunkRepositoryAdapter implements DocumentChunkRepository {

    private final JdbcClient jdbcClient;

    @Override
    public void save(UUID documentId, ArticleChunk chunk, float[] embedding) {
        jdbcClient.sql("""
                        INSERT INTO document_chunk (id, document_id, reference, content, embedding)
                        VALUES (:id, :documentId, :reference, :content, CAST(:embedding AS vector))
                        """)
                .param("id", UUID.randomUUID())
                .param("documentId", documentId)
                .param("reference", chunk.reference())
                .param("content", chunk.content())
                .param("embedding", Arrays.toString(embedding))
                .update();
    }

    @Override
    public List<ArticleChunk> findByMostSimilarEmbedding(float[] embedding, int limit) {
        return jdbcClient.sql("""
                        SELECT reference, content FROM document_chunk
                        WHERE in_force AND 1 - (embedding <=> CAST(:embedding AS vector))
                        >= 0.40 ORDER BY embedding <=> CAST (:embedding AS vector)
                        LIMIT :limit
                        """)
                .param("embedding", embedding)
                .param("limit", limit)
                .query(ArticleChunk.class)
                .list();
    }
}

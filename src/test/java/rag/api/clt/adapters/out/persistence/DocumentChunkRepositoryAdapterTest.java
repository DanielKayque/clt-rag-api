package rag.api.clt.adapters.out.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import rag.api.clt.TestcontainersConfiguration;
import rag.api.clt.domain.model.ArticleChunk;
import rag.api.clt.domain.repository.DocumentChunkRepository;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class DocumentChunkRepositoryAdapterTest {

    private static final ArticleChunk CHUNK = new ArticleChunk("Art. 134", "Art. 134 - As férias serão concedidas...");

    @Autowired
    private DocumentChunkRepository repository;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldSaveChunkWithEmbedding() {
        UUID documentId = insertDocument();
        float[] embedding = embeddingOfSize(1024);

        repository.save(documentId, CHUNK, embedding);

        Map<String, Object> row = jdbcClient.sql("""
                        SELECT id, reference, content, in_force,
                               embedding = CAST(:embedding AS vector) AS same_embedding
                        FROM document_chunk
                        WHERE document_id = :documentId
                        """)
                .param("embedding", Arrays.toString(embedding))
                .param("documentId", documentId)
                .query()
                .singleRow();

        assertThat(row.get("id")).isInstanceOf(UUID.class);
        assertThat(row)
                .containsEntry("reference", CHUNK.reference())
                .containsEntry("content", CHUNK.content())
                .containsEntry("in_force", true)
                .containsEntry("same_embedding", true);
    }

    @Test
    void shouldRejectEmbeddingWithWrongSize() {
        UUID documentId = insertDocument();

        assertThatThrownBy(() -> repository.save(documentId, CHUNK, embeddingOfSize(3)))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("expected 1024 dimensions, not 3");
    }

    @Test
    void shouldRejectChunkOfUnknownDocument() {
        assertThatThrownBy(() -> repository.save(UUID.randomUUID(), CHUNK, embeddingOfSize(1024)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private UUID insertDocument() {
        return jdbcClient.sql("""
                        INSERT INTO document (id, title, document_type, source_url, collected_at)
                        VALUES (:id, 'CLT', 'LAW', 'https://example.com/clt', CURRENT_DATE)
                        RETURNING id
                        """)
                .param("id", UUID.randomUUID())
                .query(UUID.class)
                .single();
    }

    private static float[] embeddingOfSize(int size) {
        float[] embedding = new float[size];
        for (int i = 0; i < size; i++) {
            embedding[i] = (i + 1) / 1000f;
        }
        return embedding;
    }
}

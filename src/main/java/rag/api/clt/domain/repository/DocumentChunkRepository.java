package rag.api.clt.domain.repository;

import rag.api.clt.domain.model.ArticleChunk;

import java.util.UUID;

public interface DocumentChunkRepository {

    void save(UUID documentId, ArticleChunk chunk, float[] embedding);
}
